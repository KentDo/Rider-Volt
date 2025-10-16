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
import team.five.evstationbasedrentalsystem.repository.StationRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffBillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;
    private final StationRepository stationRepository;

    /**
     * Update the status of a billing
     *
     * @param billingId The ID of the billing to update
     * @param status The new status to set
     * @return The updated billing
     */
    public Billing updateBillingStatus(Long billingId, BillingStatus status) {
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        billing.setStatus(status);
        return billingRepository.save(billing);
    }

    /**
     * Get all billings for vehicles at a staff member's station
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

        // Get all vehicles at the station
        Long stationId = staffStation.getId();

        // Find all billings for vehicles at this station
        // This can be optimized with a custom repository method if needed
        List<Billing> allBillings = billingRepository.findAll();
        return allBillings.stream()
                .filter(billing -> billing.getVehicle().getStation() != null &&
                                   billing.getVehicle().getStation().getId().equals(stationId))
                .collect(Collectors.toList());
    }

    /**
     * Add a final image to a billing when completing it
     *
     * @param billingId The ID of the billing
     * @param finalImage The final image URL
     * @return The updated billing
     */
    public Billing addFinalImageToBilling(Long billingId, String finalImage) {
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + billingId));

        billing.setFinalImage(finalImage);
        return billingRepository.save(billing);
    }
}
