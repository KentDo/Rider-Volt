package team.five.evstationbasedrentalsystem.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import team.five.evstationbasedrentalsystem.dto.response.billing.StaffBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.service.CloudinaryService;
import team.five.evstationbasedrentalsystem.service.VehicleLockService;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;
    private final VehicleRepository vehicleRepository;
    private final ObjectProvider<CloudinaryService> cloudinaryServiceProvider;
    private final VehicleLockService vehicleLockService;

    public List<StaffBillingResponse> getBillingsForStaffStation(Long staffId) {
        Account staff = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        Station station = staff.getStation();
        if (station == null) {
            throw new ResourceNotFoundException("Staff not assigned to any station");
        }
        List<Billing> billings = billingRepository.findByStationIdIncludingUnassigned(station.getId());
        return billings.stream().map(this::toStaffBillingResponse).toList();
    }

    @Transactional
    public StaffBillingResponse updatePreImageForStaff(Long billingId, MultipartFile preImage, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Kiểm tra billing thuộc station của staff
        if (billing.getVehicle() != null) {
            // Nếu đã có xe, kiểm tra xe thuộc station của staff
            if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else if (billing.getStationId() != null) {
            // Nếu chưa có xe, kiểm tra stationId được yêu cầu có phải của staff không
            if (!billing.getStationId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else {
            throw new ResourceNotFoundException("Invalid billing - no station information");
        }

        billing.setPreImage(storeBillingAsset(billing, preImage, "billing_pre", true));
        Billing updatedBilling = billingRepository.save(billing);
        return toStaffBillingResponse(updatedBilling);
    }

    @Transactional
    public StaffBillingResponse updateFinalImageForStaff(Long billingId, MultipartFile finalImage, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Kiểm tra billing thuộc station của staff
        if (billing.getVehicle() != null) {
            // Nếu đã có xe, kiểm tra xe thuộc station của staff
            if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else if (billing.getStationId() != null) {
            // Nếu chưa có xe, kiểm tra stationId được yêu cầu có phải của staff không
            if (!billing.getStationId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else {
            throw new ResourceNotFoundException("Invalid billing - no station information");
        }

        billing.setFinalImage(storeBillingAsset(billing, finalImage, "billing_final", true));
        Billing updatedBilling = billingRepository.save(billing);
        return toStaffBillingResponse(updatedBilling);
    }

    @Transactional
    public StaffBillingResponse updateContractBeforeImageForStaff(Long billingId, MultipartFile contractBeforeImage, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Kiểm tra billing thuộc station của staff
        if (billing.getVehicle() != null) {
            // Nếu đã có xe, kiểm tra xe thuộc station của staff
            if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else if (billing.getStationId() != null) {
            // Nếu chưa có xe, kiểm tra stationId được yêu cầu có phải của staff không
            if (!billing.getStationId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else {
            throw new ResourceNotFoundException("Invalid billing - no station information");
        }

        billing.setContractBeforeImage(storeBillingAsset(billing, contractBeforeImage, "contract_before", true));
        Billing updatedBilling = billingRepository.save(billing);
        return toStaffBillingResponse(updatedBilling);
    }

    @Transactional
    public StaffBillingResponse updateContractAfterImageForStaff(Long billingId, MultipartFile contractAfterImage, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Kiểm tra billing thuộc station của staff
        if (billing.getVehicle() != null) {
            // Nếu đã có xe, kiểm tra xe thuộc station của staff
            if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else if (billing.getStationId() != null) {
            // Nếu chưa có xe, kiểm tra stationId được yêu cầu có phải của staff không
            if (!billing.getStationId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else {
            throw new ResourceNotFoundException("Invalid billing - no station information");
        }

        billing.setContractAfterImage(storeBillingAsset(billing, contractAfterImage, "contract_after", true));
        Billing updatedBilling = billingRepository.save(billing);
        return toStaffBillingResponse(updatedBilling);
    }

    @Transactional
    public StaffBillingResponse approvePaymentForStaff(Long billingId, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Kiểm tra billing thuộc station của staff TRƯỚC KHI approve
        if (billing.getVehicle() != null) {
            // Nếu đã có xe, kiểm tra xe thuộc station của staff
            if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else if (billing.getStationId() != null) {
            // Nếu chưa có xe, kiểm tra stationId được yêu cầu có phải của staff không
            if (!billing.getStationId().equals(staffStation.getId())) {
                throw new ResourceNotFoundException("Billing not found in staff's station");
            }
        } else {
            throw new ResourceNotFoundException("Invalid billing - no station information");
        }

        if (billing.getStatus() != BillingStatus.WAITING)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only WAITING billings can be approved to PAYED"
            );

        // Gán xe cụ thể từ stationId và modelId khi approve payment
        if (billing.getVehicle() == null && billing.getModelId() != null && billing.getStationId() != null) {
            Vehicle vehicleToAssign = null;

            // Ưu tiên sử dụng xe đã được lock trước đó
            if (billing.getLockedVehicleId() != null) {
                Vehicle lockedVehicle = vehicleRepository.findById(billing.getLockedVehicleId()).orElse(null);

                if (lockedVehicle != null && lockedVehicle.getStatus() == VehicleStatus.LOCKED) {
                    // Xe vẫn đang lock, unlock và assign
                    vehicleLockService.unlockAndAssignVehicle(billingId);
                    vehicleToAssign = lockedVehicle;
                } else if (lockedVehicle != null && lockedVehicle.getStatus() == VehicleStatus.AVAILABLE) {
                    // Xe đã unlock về AVAILABLE nhưng vẫn có thể sử dụng
                    vehicleToAssign = lockedVehicle;
                    vehicleToAssign.setStatus(VehicleStatus.RENTED);
                    vehicleRepository.save(vehicleToAssign);
                }
            }

            // Nếu không thể sử dụng xe đã lock, tìm xe available khác TRONG CHÍNH STATION của billing
            if (vehicleToAssign == null) {
                Vehicle availableVehicle = vehicleRepository.findByStationIdAndModelIdAndStatus(
                        billing.getStationId(), // Sử dụng stationId từ billing, không phải staffStation
                        billing.getModelId(),
                        VehicleStatus.AVAILABLE.name()
                );

                if (availableVehicle == null) {
                    throw new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.CONFLICT,
                            "No AVAILABLE vehicle found for the requested station (ID: " + billing.getStationId() +
                            ") and model (ID: " + billing.getModelId() + "). " +
                            "Previous locked vehicle (ID: " + billing.getLockedVehicleId() + ") may have been expired or assigned to another booking."
                    );
                }

                // Lock và assign xe mới
                vehicleToAssign = availableVehicle;
                vehicleToAssign.setStatus(VehicleStatus.RENTED);
                vehicleRepository.save(vehicleToAssign);
            }

            // Gán xe vào billing
            billing.setVehicle(vehicleToAssign);
        }


        billing.setStatus(BillingStatus.PAYED);
        Billing updated = billingRepository.save(billing);
        return toStaffBillingResponse(updated);
    }

    /** ✅ Khi staff check-in: set startDay = Instant.now() */
    @Transactional
    public StaffBillingResponse checkInForStaff(Long billingId, Long staffId, MultipartFile preImage) {
        return checkInForStaff(billingId, staffId, preImage, null, null);
    }

    /** ✅ Khi staff check-in với contract images: set startDay = Instant.now() */
    @Transactional
    public StaffBillingResponse checkInForStaff(Long billingId, Long staffId, MultipartFile preImage,
                                               MultipartFile contractBeforeImage, MultipartFile contractAfterImage) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));
        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (billing.getVehicle() == null)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Cannot check-in billing without assigned vehicle"
            );

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId()))
            throw new ResourceNotFoundException("Billing not found in staff's station");

        if (billing.getStatus() != BillingStatus.PAYED)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only PAYED billings can be checked-in"
            );

        // Upload các ảnh nếu có
        if (preImage != null && !preImage.isEmpty()) {
            billing.setPreImage(storeBillingAsset(billing, preImage, "billing_pre", true));
        }

        if (contractBeforeImage != null && !contractBeforeImage.isEmpty()) {
            billing.setContractBeforeImage(storeBillingAsset(billing, contractBeforeImage, "contract_before", true));
        }

        if (contractAfterImage != null && !contractAfterImage.isEmpty()) {
            billing.setContractAfterImage(storeBillingAsset(billing, contractAfterImage, "contract_after", true));
        }

        // ✅ Ghi nhận thời điểm bắt đầu thuê
        billing.setActualPickupAt(Instant.now());

        billing.setStatus(BillingStatus.RENTING);
        Vehicle v = billing.getVehicle();
        v.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(v);

        Billing saved = billingRepository.save(billing);
        return toStaffBillingResponse(saved);
    }

    @Transactional
    public StaffBillingResponse checkInByPhoneForStaff(String phone, Long staffId, MultipartFile preImage) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));
        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        List<Billing> list = billingRepository.findByStatusAndRenterPhoneAndStation(BillingStatus.PAYED, phone, staffStation.getId());
        if (list.isEmpty())
            throw new ResourceNotFoundException("No PAYED billing found for phone at this station");

        return checkInForStaff(list.get(0).getId(), staffId, preImage);
    }

    /** ✅ Khi xe trả về: set endDay = Instant.now() */
    @Transactional
    public StaffBillingResponse inspectReturnForStaff(
            Long billingId,
            Long staffId,
            MultipartFile finalImage,
            Double penaltyCost,
            String note
    ) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId()))
            throw new ResourceNotFoundException("Billing not found in staff's station");

        if (billing.getStatus() != BillingStatus.RENTING)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only RENTING billings can be inspected for return"
            );

        billing.setFinalImage(storeBillingAsset(billing, finalImage, "billing_final", true));
        billing.setPenaltyCost(penaltyCost != null ? penaltyCost : 0d);
        billing.setNote(note);

        billing.setStatus(BillingStatus.DONE);
        billing.setActualReturnAt(Instant.now());


        Vehicle v = billing.getVehicle();
        v.setStatus(VehicleStatus.MAINTENANCE);
        vehicleRepository.save(v);

        Billing saved = billingRepository.save(billing);
        return toStaffBillingResponse(saved);
    }


    /** ✅ Khi khách trả phạt xong: cũng set endDay = Instant.now() */
    @Transactional
    public StaffBillingResponse approvePenaltyForStaff(Long billingId, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null)
            throw new ResourceNotFoundException("Staff is not assigned to any station");

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (billing.getVehicle() == null)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Cannot approve penalty for billing without assigned vehicle"
            );

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId()))
            throw new ResourceNotFoundException("Billing not found in staff's station");

        if (billing.getStatus() != BillingStatus.RENTING || billing.getPenaltyCost() == null || billing.getPenaltyCost() <= 0d)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Billing must be RENTING with a positive penalty to approve penalty payment"
            );

        billing.setStatus(BillingStatus.DONE);
        // ✅ Thêm thời điểm kết thúc
        billing.setActualReturnAt(Instant.now());

        Vehicle v = billing.getVehicle();
        v.setStatus(VehicleStatus.AVAILABLE);
        vehicleRepository.save(v);

        Billing saved = billingRepository.save(billing);
        return toStaffBillingResponse(saved);
    }

    public List<StaffBillingResponse> getBillingsByPhoneForStaff(String phone, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));
        Station station = staffAccount.getStation();
        if (station == null)
            throw new ResourceNotFoundException("Staff not assigned to any station");

        List<Billing> billings = billingRepository.findByRenterPhoneAndStation(phone, station.getId());
        return billings.stream().map(this::toStaffBillingResponse).toList();
    }

    public List<StaffBillingResponse> getBillingsByEmailForStaff(String email, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));
        Station station = staffAccount.getStation();
        if (station == null)
            throw new ResourceNotFoundException("Staff not assigned to any station");

        List<Billing> billings = billingRepository.findByRenterEmailAndStation(email, station.getId());
        return billings.stream().map(this::toStaffBillingResponse).toList();
    }

    private String storeBillingAsset(Billing billing, MultipartFile file, String assetType, boolean deleteExisting) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image file is required");
        }
        CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
        if (cloudinaryService != null) {
            if (deleteExisting) {
                String existingUrl = switch (assetType) {
                    case "billing_pre" -> billing.getPreImage();
                    case "billing_final" -> billing.getFinalImage();
                    default -> null;
                };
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

    private StaffBillingResponse toStaffBillingResponse(Billing billing) {
        StaffBillingResponse response = new StaffBillingResponse(billing);

        if (billing.getVehicle() == null) {
            if (billing.getLockedVehicleId() != null) {
                vehicleRepository.findById(billing.getLockedVehicleId()).ifPresent(vehicle -> {
                    response.setVehicleId(vehicle.getId());
                    response.setVehicleLicensePlate(vehicle.getCode());
                    if (vehicle.getModel() != null) {
                        response.setVehicleModel(vehicle.getModel().getName());
                    }
                    if (vehicle.getStation() != null) {
                        response.setStationId(vehicle.getStation().getId());
                        response.setStationName(vehicle.getStation().getName());
                    }
                });
            } else if (billing.getModelId() != null && billing.getStationId() != null) {
                String[] candidateStatuses = {
                        VehicleStatus.LOCKED.name(),
                        VehicleStatus.AVAILABLE.name()
                };
                vehicleRepository.findByStationIdAndModelIdAndStatusList(
                        billing.getStationId(),
                        billing.getModelId(),
                        candidateStatuses
                ).stream().findFirst().ifPresent(vehicle -> {
                    response.setVehicleId(vehicle.getId());
                    response.setVehicleLicensePlate(vehicle.getCode());
                    if (vehicle.getModel() != null) {
                        response.setVehicleModel(vehicle.getModel().getName());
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
}
