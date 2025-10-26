package team.five.evstationbasedrentalsystem.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.response.billing.StaffBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;

@Service
@RequiredArgsConstructor
public class BillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;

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
        Billing updatedBilling = billingRepository.save(billing);
        return new StaffBillingResponse(updatedBilling);
    }
}
