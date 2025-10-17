package team.five.evstationbasedrentalsystem.service.billing;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffBillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;
    private final EntityManager entityManager;

    /**
     * Update the status of a billing
     *
     * @param billingId The ID of the billing to update
     * @param status The new status to set
     * @return The updated billing
     */
    @Transactional
    public Billing updateBillingStatus(Long billingId, BillingStatus status) {
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Use native query to handle PostgreSQL enum casting
        entityManager.createNativeQuery("UPDATE billings SET status = CAST(? AS billings_status) WHERE id = ?")
                .setParameter(1, status.name())
                .setParameter(2, billingId)
                .executeUpdate();

        // Refresh the entity to get the updated state
        entityManager.refresh(billing);
        return billing;
    }

    /**
     * Get all billings for a staff member's station
     *
     * @param staffId The ID of the staff member
     * @return List of billings for the staff's station
     */
    public List<Billing> getStationBillings(Long staffId) {
        // Get the staff member's account
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        // Get the staff member's station
        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        // Get all billings and filter by vehicle's station
        return billingRepository.findAll().stream()
                .filter(billing -> billing.getVehicle().getStation().getId().equals(staffStation.getId()))
                .collect(Collectors.toList());
    }

    /**
     * Add final image to a billing
     *
     * @param billingId The ID of the billing
     * @param finalImage The URL of the final image
     * @return The updated billing
     */
    public Billing addFinalImageToBilling(Long billingId, String finalImage) {
        // First check if the billing exists
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        // Set the final image
        billing.setFinalImage(finalImage);

        // Save and return the updated billing
        return billingRepository.save(billing);
    }
}
