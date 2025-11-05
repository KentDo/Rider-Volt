package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.service.payment.PaymentLinkCache;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleLockService {

    private final VehicleRepository vehicleRepository;
    private final BillingRepository billingRepository;
    private final PaymentLinkCache paymentLinkCache;

    /**
     * Lock xe cho billing trong khoảng thời gian nhất định
     */
    @Transactional
    public Vehicle lockVehicleForBilling(Long stationId, Long modelId, Long billingId, int lockDurationSeconds) {
        // Tìm xe available cho model và station
        Vehicle vehicle = vehicleRepository.findByStationIdAndModelIdAndStatus(
                stationId, modelId, VehicleStatus.AVAILABLE.name());

        if (vehicle == null) {
            throw new RuntimeException("No available vehicle found for model " + modelId + " at station " + stationId);
        }

        // Lock xe
        vehicle.setStatus(VehicleStatus.LOCKED);
        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Cập nhật billing với thông tin lock
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new RuntimeException("Billing not found: " + billingId));

        billing.setVehicle(savedVehicle);
        billing.setLockExpiredAt(Instant.now().plusSeconds(lockDurationSeconds));
        billingRepository.save(billing);

        // Schedule unlock sau khi hết thời gian (backup mechanism)
        scheduleUnlockVehicle(vehicle.getId(), billingId, lockDurationSeconds);

        return savedVehicle;
    }

    /**
     * Unlock xe khi thanh toán thành công - gán xe vào billing
     */
    @Transactional
    public void unlockAndAssignVehicle(Long billingId) {
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new RuntimeException("Billing not found: " + billingId));

        Vehicle vehicle = billing.getVehicle();
        if (vehicle != null && vehicle.getStatus() == VehicleStatus.LOCKED) {
            vehicle.setStatus(VehicleStatus.LOCKED);
            vehicleRepository.save(vehicle);

            billing.setLockExpiredAt(null);
            billing.setPaymentExpiredAt(null);
            billing.setCurrentOrderCode(null);
            billingRepository.save(billing);
            paymentLinkCache.remove(billingId);
        }
    }

    /**
     * Release lock khi hết thời gian hoặc hủy thanh toán
     */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void releaseLock(Long billingId) {
        Billing billing = billingRepository.findById(billingId)
                .orElse(null);

        if (billing != null) {
            Vehicle lockedVehicle = null;
            if (billing.getVehicle() != null) {
                Long vehicleId = billing.getVehicle().getId();
                if (vehicleId != null) {
                    lockedVehicle = vehicleRepository.findById(vehicleId).orElse(null);
                }
            }

            if (lockedVehicle != null && lockedVehicle.getStatus() == VehicleStatus.LOCKED) {
                lockedVehicle.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(lockedVehicle);
                log.info("✅ Unlocked vehicle {} for billing {}", lockedVehicle.getId(), billingId);
            }

            billing.setLockExpiredAt(null);
            billing.setPaymentExpiredAt(null);
            billing.setCurrentOrderCode(null);
            if (billing.getStatus() == BillingStatus.WAITING) {
                billing.setStatus(BillingStatus.CANCELLED);
                log.info("✅ Cancelled expired billing {}", billingId);
            }
            billingRepository.save(billing);
            paymentLinkCache.remove(billingId);
        }
    }

    /**
     * Schedule việc unlock xe sau khoảng thời gian (backup mechanism)
     */
    @Async
    public CompletableFuture<Void> scheduleUnlockVehicle(Long vehicleId, Long billingId, int delaySeconds) {
        return CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(delaySeconds * 1000L);

                // Kiểm tra xem billing đã thanh toán chưa
                Billing billing = billingRepository.findById(billingId).orElse(null);
                if (billing != null && billing.getVehicle() != null
                    && billing.getVehicle().getId().equals(vehicleId)
                    && billing.getVehicle().getStatus() == VehicleStatus.LOCKED) {
                    // Nếu chưa thanh toán, release lock
                    releaseLock(billingId);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("Error in scheduled lock release for vehicle {} billing {}: {}",
                        vehicleId, billingId, e.getMessage());
            }
        });
    }

    /**
     * Scheduled task: Kiểm tra và unlock các vehicle/billing đã hết hạn mỗi 30 giây
     * Đây là mechanism chính để đảm bảo unlock tự động
     */
    @Scheduled(fixedRate = 30000) // Chạy mỗi 30 giây
    @Transactional
    public void checkAndReleaseExpiredLocks() {
        Instant now = Instant.now();
        
        // Tìm các billing có status WAITING và đã hết hạn lock hoặc payment (query tối ưu)
        List<Billing> expiredBillings = billingRepository.findExpiredBillings(BillingStatus.WAITING, now);

        if (!expiredBillings.isEmpty()) {
            log.info("🔍 Found {} expired billing(s), releasing locks...", expiredBillings.size());
            
            for (Billing billing : expiredBillings) {
                try {
                    releaseLock(billing.getId());
                } catch (Exception e) {
                    log.error("❌ Error releasing lock for billing {}: {}", billing.getId(), e.getMessage(), e);
                }
            }
        }
    }

    @Transactional
    public Billing ensureNotExpired(Billing billing) {
        if (billing == null) {
            return null;
        }
        if (billing.getStatus() != BillingStatus.WAITING) {
            return billing;
        }

        Instant now = Instant.now();
        Instant expiry = billing.getLockExpiredAt();
        if (expiry == null || expiry.isAfter(now)) {
            expiry = billing.getPaymentExpiredAt();
        }

        if (expiry != null && !expiry.isAfter(now)) {
            releaseLock(billing.getId());
            return billingRepository.findById(billing.getId()).orElse(billing);
        }
        return billing;
    }
}
