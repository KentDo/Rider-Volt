package team.five.evstationbasedrentalsystem.service.billing;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.StationRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.service.CloudinaryService;
import team.five.evstationbasedrentalsystem.service.VehicleLockService;
import team.five.evstationbasedrentalsystem.service.payment.PayOSPaymentService;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class RenterBillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;
    private final VehicleRepository vehicleRepository;
    private final StationRepository stationRepository;
    private final ObjectProvider<CloudinaryService> cloudinaryServiceProvider;
    private final VehicleLockService vehicleLockService;
    private final PayOSPaymentService payOSPaymentService;

    /**
     * Create a new billing for a vehicle
     *
     * @param renterId The ID of the renter
     * @param request The billing request details
     * @return The created billing
     */
    @Transactional
    public RenterBillingResponse createBilling(Long renterId, CreateBillingRequest request) {
        Account renter = accountRepository.findById(renterId)
                .orElseThrow(() -> new ResourceNotFoundException("Renter not found"));

        // Business rule: INACTIVE renter cannot create a rental
        if ("INACTIVE".equals(renter.getStatus())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN,
                    "Your account is INACTIVE and cannot create a rental. Please complete verification or contact support."
            );
        }

        // Validate request times
        if (request.getPlannedStartDate() == null || request.getPlannedEndDate() == null
                || !request.getPlannedEndDate().isAfter(request.getPlannedStartDate())) {
            throw new IllegalArgumentException("Invalid planned start/end date");
        }

        // Kiểm tra có ít nhất 1 xe available cho model và station này
        List<Vehicle> availableVehicles = vehicleRepository.findByStationIdAndModelIdAndStatusList(
                request.getStationId(),
                request.getModelId(),
                new String[]{VehicleStatus.AVAILABLE.name()}
        );

        if (availableVehicles.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.CONFLICT,
                "No AVAILABLE vehicle found for the given station and model"
            );
        }

        // Lấy model để tính giá
        Vehicle sampleVehicle = availableVehicles.get(0);
        long rentedDays = ChronoUnit.DAYS.between(request.getPlannedStartDate(), request.getPlannedEndDate());
        if (rentedDays < 1) rentedDays = 1;

        BigDecimal pricePerDay = sampleVehicle.getModel().getPricePerDay();
        BigDecimal totalPriceDecimal = pricePerDay.multiply(BigDecimal.valueOf(rentedDays));
        Double totalPrice = totalPriceDecimal.doubleValue();

        Billing billing = new Billing();
        billing.setRenter(renter);
        billing.setModelId(request.getModelId()); // Chỉ lưu modelId, chưa gán xe chính thức
        billing.setStationId(request.getStationId()); // Lưu stationId được yêu cầu
        billing.setVehicle(null); // Xe sẽ được gán khi thanh toán xong
        billing.setRentedDay((int) rentedDays);
        billing.setBookingTime(Instant.now());
        billing.setPlannedStartDate(request.getPlannedStartDate());
        billing.setPlannedEndDate(request.getPlannedEndDate());
        billing.setActualPickupAt(null);
        billing.setActualReturnAt(null);
        billing.setStatus(BillingStatus.WAITING);
        billing.setTotalPrice(totalPrice);
        billing.setPreImage("");
        billing.setFinalImage("");

        Billing saved = billingRepository.save(billing);

        // Khóa một xe sớm để hiển thị cho khách trong thời gian chờ thanh toán
        try {
            vehicleLockService.lockVehicleForBilling(
                    request.getStationId(),
                    request.getModelId(),
                    saved.getId(),
                    60 // 1 phút chờ thanh toán
            );
        } catch (RuntimeException ex) {
            // Nếu không lock được xe, hủy billing để tránh đơn không hợp lệ
            billingRepository.deleteById(saved.getId());
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Không thể khóa xe cho đơn này: " + ex.getMessage(),
                    ex
            );
        }

        // ✅ Tự động tạo payment link trên PayOS sau khi tạo billing thành công
        try {
            payOSPaymentService.createPaymentLink(renterId, saved.getId());
            log.info("✅ Tự động tạo payment link PayOS cho billing {}", saved.getId());
        } catch (Exception ex) {
            // Nếu không tạo được payment link, log lỗi nhưng không fail billing
            // Người dùng có thể tạo payment link sau bằng endpoint riêng
            log.error("❌ Không thể tự động tạo payment link PayOS cho billing {}: {}", saved.getId(), ex.getMessage(), ex);
            // Không throw exception để billing vẫn được tạo, user có thể tạo payment link sau
        }

        Billing refreshed = billingRepository.findById(saved.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found after locking vehicle"));

        return convertToResponse(refreshed);

    }

    /**
     * Get all billings for a specific renter
     *
     * @param renterId The ID of the renter
     * @return List of billings for the renter
     */
    public List<RenterBillingResponse> getRenterBillings(Long renterId) {
        // Check if renter exists
        if (!accountRepository.existsById(renterId)) {
            throw new ResourceNotFoundException("Renter not found with id: " + renterId);
        }

        return convertToResponse( billingRepository.findByRenterId(renterId));
    }

    /**
     * Get all billings for a specific renter by status
     *
     * @param renterId The ID of the renter
     * @param status The status of the billing
     * @return List of billings for the renter with the specified status
     */
    public List<Billing> getRenterBillingsByStatus(Long renterId, BillingStatus status) {
        // Check if renter exists
        if (!accountRepository.existsById(renterId)) {
            throw new ResourceNotFoundException("Renter not found with id: " + renterId);
        }

        return billingRepository.findByRenterIdAndStatus(renterId, status);
    }

    /**
     * Get billing list for renter with optional status, mapped to response
     */
    public List<RenterBillingResponse> getRenterBillings(Long renterId, BillingStatus status) {
        if (status == null) {
            return getRenterBillings(renterId);
        }
        return convertToResponse(billingRepository.findByRenterIdAndStatus(renterId, status));
    }

    /**
     * Get billing detail for renter ensuring ownership
     */
    public RenterBillingResponse getRenterBillingDetail(Long renterId, Long billingId) {
        // Check ownership
        Billing b = billingRepository.findByIdAndRenterId(billingId, renterId);
        if (b == null) {
            throw new ResourceNotFoundException("Billing not found for renter: " + billingId);
        }
        return convertToResponse(b);
    }

    /**
     * Get renter billing history with pagination and optional filters
     */
    public Page<RenterBillingResponse> getRenterBillings(
            Long renterId,
            BillingStatus status,
            Instant from,
            Instant to,
            Pageable pageable
    ) {
        if (!accountRepository.existsById(renterId)) {
            throw new ResourceNotFoundException("Renter not found with id: " + renterId);
        }
    java.util.List<BillingStatus> allowed = java.util.List.of(BillingStatus.DONE, BillingStatus.CANCELLED);
    Page<Billing> page = billingRepository.searchRenterBillings(
        renterId,
        status,
        from,
        to,
        allowed,
        pageable
    );
        return page.map(RenterBillingResponse::new);
    }

    /**
     * Simple history: all DONE or CANCELLED bills for renter (no paging/time)
     */
    public List<RenterBillingResponse> getRenterHistory(Long renterId) {
        if (!accountRepository.existsById(renterId)) {
            throw new ResourceNotFoundException("Renter not found with id: " + renterId);
        }
        java.util.List<BillingStatus> statuses = java.util.List.of(BillingStatus.DONE, BillingStatus.CANCELLED);
        List<Billing> list = billingRepository.findByRenterIdAndStatusIn(renterId, statuses);
        return convertToResponse(list);
    }

    /**
     * Renter check-in request: set pre-image while keeping status PAYED.
     * Staff will later approve check-in to move PAYED -> RENTING.
     */
    public RenterBillingResponse renterCheckIn(Long renterId, Long billingId, MultipartFile preImage) {
        Billing billing = billingRepository.findByIdAndRenterId(billingId, renterId);
        if (billing == null) {
            throw new ResourceNotFoundException("Billing not found for renter: " + billingId);
        }
        if (billing.getStatus() != BillingStatus.PAYED) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Billing status must be PAYED to request check-in"
            );
        }
        String uploadedUrl = storeBillingAsset(billing, preImage, "billing_pre", true);
        billing.setPreImage(uploadedUrl);
        return convertToResponse(billingRepository.save(billing));
    }

    /**
     * Renter check-out: set final-image, optional penalty, and move status from RENTING -> DONE
     */
    public RenterBillingResponse renterCheckOut(Long renterId, Long billingId, MultipartFile finalImage) {
        Billing billing = billingRepository.findByIdAndRenterId(billingId, renterId);
        if (billing == null) {
            throw new ResourceNotFoundException("Billing not found for renter: " + billingId);
        }
        if (billing.getStatus() != BillingStatus.RENTING) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Billing status must be RENTING to check-out"
            );
        }
        String uploadedUrl = storeBillingAsset(billing, finalImage, "billing_final", true);
        billing.setFinalImage(uploadedUrl);
        return convertToResponse(billingRepository.save(billing));
    }
    private RenterBillingResponse convertToResponse(Billing billing) {
        billing = vehicleLockService.ensureNotExpired(billing);
        RenterBillingResponse response = new RenterBillingResponse(billing);

        if (billing.getVehicle() == null) {
            // Nếu chưa có xe chính thức nhưng có stationId, lấy station name
            if (billing.getStationId() != null) {
                stationRepository.findById(billing.getStationId()).ifPresent(station -> {
                    response.setStationId(station.getId());
                    response.setStationName(station.getName());
                });
            }
            if (billing.getModelId() != null && billing.getStationId() != null) {
                // Hiển thị thông tin xe mẫu (chưa lock) để renter hình dung
                String[] candidateStatuses = {
                        VehicleStatus.LOCKED.name(),
                        VehicleStatus.AVAILABLE.name()
                };
                vehicleRepository.findByStationIdAndModelIdAndStatusList(
                        billing.getStationId(),
                        billing.getModelId(),
                        candidateStatuses
                ).stream().findFirst().ifPresent(vehicle -> {
                    response.setVehicleLicensePlate(vehicle.getCode());
                    if (vehicle.getModel() != null) {
                        response.setVehicleModel(vehicle.getModel().getName());
                        response.setVehiclePhotoUrl(vehicle.getModel().getPhotoUrl());
                    }
                    if (vehicle.getStation() != null) {
                        response.setStationId(vehicle.getStation().getId());
                        response.setStationName(vehicle.getStation().getName());
                    }
                });
            }
        }

        return response;
    }
    private List<RenterBillingResponse> convertToResponse(List<Billing> billings) {
        return billings.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public RenterBillingResponse cancelBilling(Long renterId, Long billingId) {
        Billing billing = billingRepository.findByIdAndRenterId(billingId, renterId);
        if (billing == null) {
            throw new ResourceNotFoundException("Billing not found for renter: " + billingId);
        }

        if (billing.getStatus() != BillingStatus.WAITING) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only billings with status WAITING can be cancelled."
            );
        }

        // Giải phóng xe đang lock (nếu có) và cập nhật trạng thái
        vehicleLockService.releaseLock(billing.getId());

        // Làm mới billing sau khi release để phản ánh trạng thái mới
        Billing updated = billingRepository.findById(billing.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found after cancellation"));

        // Nếu đã gán xe (trường hợp hiếm) thì mở lại
        Vehicle vehicle = updated.getVehicle();
        if (vehicle != null) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
            updated.setVehicle(null);
        }

        if (updated.getStatus() != BillingStatus.CANCELLED) {
            updated.setStatus(BillingStatus.CANCELLED);
        }

        Billing saved = billingRepository.save(updated);
        return convertToResponse(saved);
    }
    private String storeBillingAsset(Billing billing, MultipartFile file, String assetType, boolean deleteExisting) {
        if (file == null || file.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Image file is required"
            );
        }

        CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
        if (cloudinaryService != null) {
            if (deleteExisting) {
                String existingUrl = "billing_pre".equals(assetType) ? billing.getPreImage() : billing.getFinalImage();
                if (StringUtils.hasText(existingUrl)) {
                    cloudinaryService.deleteAsset(existingUrl);
                }
            }
            CloudinaryService.UploadResult uploadResult =
                    cloudinaryService.uploadAsset(file, "billing", billing.getId(), assetType);
            return uploadResult.secureUrl();
        }
        return file.getOriginalFilename();
    }
}
