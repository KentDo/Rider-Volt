package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.five.evstationbasedrentalsystem.entity.Billing;

public interface BillingRepository extends JpaRepository<Billing, Long> {
    Billing findByBookingId(Long bookingId);
}