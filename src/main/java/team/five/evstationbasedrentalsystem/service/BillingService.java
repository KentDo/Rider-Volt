package team.five.evstationbasedrentalsystem.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;
    private final VehicleRepository vehicleRepository;

    public java.util.List<StaffBillingResponse> getBillingsForStaffStation(Long staffId) {
        Account staff = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        Station station = staff.getStation();
        if (station == null) {
            throw new ResourceNotFoundException("Staff not assigned to any station");
        }
        java.util.List<Billing> billings = billingRepository.findByVehicle_Station_Id(station.getId());
        return billings.stream().map(StaffBillingResponse::new).toList();
    }

    /**
     * Update pre-image for billing by staff members
     * Staff can only update billings for vehicles in their station
     */
    @Transactional
    public StaffBillingResponse updatePreImageForStaff(Long billingId, String preImage, Long staffId) {
        // Get the staff member's station

        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        // Get the billing and check if the vehicle belongs to staff's station
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Billing not found in staff's station");
        }

        // Update the pre-image
        billing.setPreImage(preImage);
        Billing updatedBilling = billingRepository.save(billing);
        return new StaffBillingResponse(updatedBilling);
    }

    /**
     * Update final-image for billing by staff members
     * Staff can only update billings for vehicles in their station
     */
    @Transactional
    public StaffBillingResponse updateFinalImageForStaff(Long billingId, String finalImage, Long staffId) {
        // Get the staff member's station
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        // Get the billing and check if the vehicle belongs to staff's station
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Billing not found in staff's station");
        }

        // Update the final-image
        billing.setFinalImage(finalImage);
        if (billing.getActualReturnAt() == null) {
            billing.setActualReturnAt(Instant.now());
        }
        Billing updatedBilling = billingRepository.save(billing);
        return new StaffBillingResponse(updatedBilling);
    }

    /**
     * Approve payment manually by staff: transition WAITING -> PAYED
     * Staff can only approve billings for vehicles in their station
     */
    @Transactional
    public StaffBillingResponse approvePaymentForStaff(Long billingId, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Billing not found in staff's station");
        }

        if (billing.getStatus() != BillingStatus.WAITING) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only WAITING billings can be approved to PAYED"
            );
        }

        billing.setStatus(BillingStatus.PAYED);
        Billing updated = billingRepository.save(billing);
        return new StaffBillingResponse(updated);
    }

    /**
     * Staff check-in by billing id: PAYED -> RENTING, set optional preImage and mark vehicle RENTED
     */
    @Transactional
    public StaffBillingResponse checkInForStaff(Long billingId, Long staffId, String preImage) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));
        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));
        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Billing not found in staff's station");
        }
        if (billing.getStatus() != BillingStatus.PAYED) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only PAYED billings can be checked-in"
            );
        }
        if (preImage != null && !preImage.isBlank()) {
            billing.setPreImage(preImage);
        }
        billing.setStatus(BillingStatus.RENTING);
        if (billing.getActualPickupAt() == null) {
            billing.setActualPickupAt(Instant.now());
        }
        Vehicle v = billing.getVehicle();
        v.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(v);
        Billing saved = billingRepository.save(billing);
        return new StaffBillingResponse(saved);
    }

    /**
     * Staff check-in by renter phone: find a PAYED billing at staff's station and check-in
     */
    @Transactional
    public StaffBillingResponse checkInByPhoneForStaff(String phone, Long staffId, String preImage) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));
        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }
        java.util.List<Billing> list = billingRepository.findByStatusAndRenterPhoneAndStation(BillingStatus.PAYED, phone, staffStation.getId());
        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No PAYED billing found for phone at this station");
        }
        return checkInForStaff(list.get(0).getId(), staffId, preImage);
    }

    /**
     * Staff inspects the returned vehicle.
     * - If penaltyCost is null or <= 0: finalize rental -> DONE
     * - If penaltyCost > 0: set penalty and keep status as RENTING (waiting for renter penalty payment)
     */
    @jakarta.transaction.Transactional
    public StaffBillingResponse inspectReturnForStaff(Long billingId, Long staffId, String finalImage, Double penaltyCost, String note) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Billing not found in staff's station");
        }

        if (billing.getStatus() != BillingStatus.RENTING) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only RENTING billings can be inspected for return"
            );
        }

        billing.setFinalImage(finalImage);
        billing.setPenaltyCost(penaltyCost != null ? penaltyCost : 0d);
        billing.setNote(note);
        if (billing.getActualReturnAt() == null) {
            billing.setActualReturnAt(Instant.now());
        }
        billing.setStatus(BillingStatus.DONE);

        // Vehicle always goes to MAINTENANCE status after inspection
        Vehicle v = billing.getVehicle();
        v.setStatus(VehicleStatus.MAINTENANCE);
        vehicleRepository.save(v);

        Billing saved = billingRepository.save(billing);
        return new StaffBillingResponse(saved);
    }

    /**
     * After renter pays the penalty (out-of-band), staff approves to finalize -> DONE.
     */
    @jakarta.transaction.Transactional
    public StaffBillingResponse approvePenaltyForStaff(Long billingId, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        if (!billing.getVehicle().getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Billing not found in staff's station");
        }

        if (billing.getStatus() != BillingStatus.RENTING) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Billing must be RENTING to approve penalty payment"
            );
        }
        if (billing.getPenaltyCost() == null || billing.getPenaltyCost() <= 0d) {
            // No penalty, finalize immediately
            billing.setPenaltyCost(0d);
            billing.setStatus(BillingStatus.DONE);
            if (billing.getActualReturnAt() == null) {
                billing.setActualReturnAt(Instant.now());
            }
            Vehicle v = billing.getVehicle();
            if (v != null) {
                v.setStatus(VehicleStatus.MAINTENANCE);
                vehicleRepository.save(v);
            }
            Billing saved = billingRepository.save(billing);
            return new StaffBillingResponse(saved);
        }

        // Penalty present and (per pre-condition) renter has paid it
        if (billing.getActualReturnAt() == null) {
            billing.setActualReturnAt(Instant.now());
        }
        billing.setStatus(BillingStatus.DONE);
        Vehicle v = billing.getVehicle();
        if (v != null) {
            v.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(v);
        }
        Billing saved = billingRepository.save(billing);
        return new StaffBillingResponse(saved);
    }

    /**
     * API 1: Lấy tất cả billing của một trạm theo số điện thoại
     */
    public java.util.List<StaffBillingResponse> getBillingsByPhoneForStaff(String phone, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        java.util.List<Billing> billings = billingRepository.findByRenterPhoneAndStation(
            phone, staffStation.getId()
        );

        return billings.stream().map(StaffBillingResponse::new).toList();
    }

    /**
     * API 1b: Lấy tất cả billing của một trạm theo email
     */
    public java.util.List<StaffBillingResponse> getBillingsByEmailForStaff(String email, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        java.util.List<Billing> billings = billingRepository.findByRenterEmailAndStation(
            email, staffStation.getId()
        );

        return billings.stream().map(StaffBillingResponse::new).toList();
    }

    /**
     * API 2: Check-in billing (PAYED -> RENTING) với preImage
     */
    @Transactional
    public StaffBillingResponse checkInBillingForStaff(Long billingId, String preImage, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        // Sử dụng method mới trong repository để đảm bảo billing thuộc station của staff
        Billing billing = billingRepository.findByIdAndStationId(billingId, staffStation.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found in staff's station"));

        if (billing.getStatus() != BillingStatus.PAYED) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Only PAYED billings can be checked-in to RENTING"
            );
        }

        // Cập nhật preImage và status
        billing.setPreImage(preImage);
        billing.setStatus(BillingStatus.RENTING);
        if (billing.getActualPickupAt() == null) {
            billing.setActualPickupAt(Instant.now());
        }

        // Cập nhật status của vehicle
        Vehicle vehicle = billing.getVehicle();
        vehicle.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(vehicle);

        Billing savedBilling = billingRepository.save(billing);
        return new StaffBillingResponse(savedBilling);
    }
}
