package team.five.evstationbasedrentalsystem.service.billing;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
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

        // Business rule: INACTIVE renter cannot create a rental
        if (renter.getStatus() == AccountStatus.INACTIVE) {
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

        // Use existing repository method that returns List and take the first element safely
    Vehicle vehicle = vehicleRepository.findByStationIdAndModelIdAndStatus(
                request.getStationId(),
                request.getModelId(),
                VehicleStatus.AVAILABLE.name()

        );
    if (vehicle == null) {
        throw new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.CONFLICT,
            "No AVAILABLE vehicle found for the given station and model"
        );
    }



        long rentedDays = ChronoUnit.DAYS.between(request.getPlannedStartDate(), request.getPlannedEndDate());
        if (rentedDays < 1) rentedDays = 1;

        BigDecimal pricePerDay = vehicle.getModel().getPricePerDay();
        BigDecimal totalPriceDecimal = pricePerDay.multiply(BigDecimal.valueOf(rentedDays));
        Double totalPrice = totalPriceDecimal.doubleValue();

        Billing billing = new Billing();
        billing.setRenter(renter);
        billing.setVehicle(vehicle);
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
    public RenterBillingResponse renterCheckIn(Long renterId, Long billingId, String preImage) {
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
        if (preImage != null && !preImage.isBlank()) {
            billing.setPreImage(preImage);
        }
        return convertToResponse(billingRepository.save(billing));
    }

    /**
     * Renter check-out: set final-image, optional penalty, and move status from RENTING -> DONE
     */
    public RenterBillingResponse renterCheckOut(Long renterId, Long billingId, String finalImage) {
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
        // Renter requests return: provide final image; Staff will inspect and finalize
        billing.setFinalImage(finalImage);
        return convertToResponse(billingRepository.save(billing));
    }
    private RenterBillingResponse convertToResponse(Billing billing) {
        return new RenterBillingResponse(billing);
    }
    private List<RenterBillingResponse> convertToResponse(List<Billing> billings) {
        return billings.stream()
                .map(RenterBillingResponse::new)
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

        billing.setStatus(BillingStatus.CANCELLED);

        Vehicle vehicle = billing.getVehicle();
        if (vehicle != null) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        Billing updatedBilling = billingRepository.save(billing);
        return convertToResponse(updatedBilling);
    }
}
