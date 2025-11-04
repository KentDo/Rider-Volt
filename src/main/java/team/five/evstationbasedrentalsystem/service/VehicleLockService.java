package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleLockService {

    private final VehicleRepository vehicleRepository;
    private final BillingRepository billingRepository;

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

        billing.setLockedVehicleId(vehicle.getId());
        billing.setLockExpiredAt(Instant.now().plusSeconds(lockDurationSeconds));
        billingRepository.save(billing);

        // Schedule unlock sau khi hết thời gian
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

        if (billing.getLockedVehicleId() != null) {
            Vehicle vehicle = vehicleRepository.findById(billing.getLockedVehicleId())
                    .orElse(null);

            if (vehicle != null && vehicle.getStatus() == VehicleStatus.LOCKED) {
                // Gán xe vào billing
                billing.setVehicle(vehicle);
                vehicle.setStatus(VehicleStatus.RENTED);
                vehicleRepository.save(vehicle);

                // Clear lock info
                billing.setLockedVehicleId(null);
                billing.setLockExpiredAt(null);
                billingRepository.save(billing);
            }
        }
    }

    /**
     * Release lock khi hết thời gian hoặc hủy thanh toán
     */
    @Transactional
    public void releaseLock(Long billingId) {
        Billing billing = billingRepository.findById(billingId)
                .orElse(null);

        if (billing != null && billing.getLockedVehicleId() != null) {
            Vehicle vehicle = vehicleRepository.findById(billing.getLockedVehicleId())
                    .orElse(null);

            if (vehicle != null && vehicle.getStatus() == VehicleStatus.LOCKED) {
                vehicle.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle);

                // Clear lock info
                billing.setLockedVehicleId(null);
                billing.setLockExpiredAt(null);
                billingRepository.save(billing);
            }
        }
    }

    /**
     * Schedule việc unlock xe sau khoảng thời gian
     */
    @Async
    public CompletableFuture<Void> scheduleUnlockVehicle(Long vehicleId, Long billingId, int delaySeconds) {
        return CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(delaySeconds * 1000L);

                // Kiểm tra xem billing đã thanh toán chưa
                Billing billing = billingRepository.findById(billingId).orElse(null);
                if (billing != null && billing.getLockedVehicleId() != null
                    && billing.getLockedVehicleId().equals(vehicleId)) {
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
}
