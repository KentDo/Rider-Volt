package team.five.evstationbasedrentalsystem.service.billing;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.math.BigDecimal;
import java.util.Optional;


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
    public RenterBillingResponse createBilling(Long renterId, CreateBillingRequest request) {
        Account renter = accountRepository.findById(renterId)
                .orElseThrow(() -> new ResourceNotFoundException("Renter not found"));

        // Validate request times
        if (request.getStartDay() == null || request.getEndDay() == null || request.getEndDay().isBefore(request.getStartDay())) {
            throw new IllegalArgumentException("Invalid startDay/endDay");
        }

        // Use existing repository method that returns List and take the first element safely
        Vehicle vehicle = vehicleRepository.findByStationIdAndModelIdAndStatus(
                request.getStationId(),
                request.getModelId(),
                VehicleStatus.AVAILABLE.name()

        );





        long rentedDays = ChronoUnit.DAYS.between(request.getStartDay(), request.getEndDay()) + 1;
        if (rentedDays < 1) rentedDays = 1;

        BigDecimal pricePerDay = vehicle.getModel().getPricePerDay();
        BigDecimal totalPriceDecimal = pricePerDay.multiply(BigDecimal.valueOf(rentedDays));
        Double totalPrice = totalPriceDecimal.doubleValue();

        Billing billing = new Billing();
        billing.setRenter(renter);
        billing.setVehicle(vehicle);
        billing.setRentedDay((int) rentedDays);
        billing.setBookingTime(Instant.now());
        billing.setStartDay(request.getStartDay());
        billing.setEndDay(request.getEndDay());
        billing.setStatus(BillingStatus.WAITING);
        billing.setTotalPrice(totalPrice);
        billing.setPreImage("");
        billing.setFinalImage("");

        return convertToResponse(billingRepository.save(billing));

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

        return billingRepository.findByRenterIdAndStatus(renterId, status.name());
    }
    private RenterBillingResponse convertToResponse(Billing billing) {
        return new RenterBillingResponse(billing);
    }
    private List<RenterBillingResponse> convertToResponse(List<Billing> billings) {
        return billings.stream()
                .map(RenterBillingResponse::new)
                .toList();
    }
}
