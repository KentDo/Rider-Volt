package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Billing;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {
    @Query("SELECT b FROM Billing b WHERE b.renter.id = :renterId")
    List<Billing> findByRenterId(@Param("renterId") Long renterId);

    @Query("SELECT b FROM Billing b WHERE b.vehicle.id = :vehicleId")
    List<Billing> findByVehicleId(@Param("vehicleId") Long vehicleId);
}
