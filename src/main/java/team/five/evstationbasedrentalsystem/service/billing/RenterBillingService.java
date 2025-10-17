package team.five.evstationbasedrentalsystem.service.billing;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RenterBillingService {
    private final BillingRepository billingRepository;
    private final AccountRepository accountRepository;
    private final VehicleRepository vehicleRepository;

    /**
     * Create a new billing for a vehicle
     *
     * @param renterId The ID of the renter
     * @param request The billing request details
     * @return The created billing
     */
    public Billing createBilling(Long renterId, CreateBillingRequest request) {
        Account renter = accountRepository.findById(renterId)
                .orElseThrow(() -> new ResourceNotFoundException("Renter not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        Billing billing = new Billing();
        billing.setRenter(renter);
        billing.setVehicle(vehicle);
        billing.setRentedDay(request.getRentedDay());
        billing.setBookingTime(Instant.now());
        billing.setStartTime(request.getStartTime());
        billing.setEndTime(request.getEndTime());
        billing.setPreImage(request.getPreImage());
        billing.setStatus(BillingStatus.WAITING);

        return billingRepository.save(billing);
    }

    /**
     * Get all billings for a specific renter
     *
     * @param renterId The ID of the renter
     * @return List of billings for the renter
     */
    public List<Billing> getRenterBillings(Long renterId) {
        // Check if renter exists
        if (!accountRepository.existsById(renterId)) {
            throw new ResourceNotFoundException("Renter not found with id: " + renterId);
        }

        return billingRepository.findByRenterId(renterId);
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

        return billingRepository.findByRenterIdAndStatus(renterId, status.name());
    }
}
