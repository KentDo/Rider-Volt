package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Billing;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {
    List<Billing> findByRenterId(@Param("renterId") Long renterId);

    List<Billing> findByVehicleId(@Param("vehicleId") Long vehicleId);

    // Add native query methods that properly handle PostgreSQL enum casting
    @Query(value = "SELECT * FROM billings WHERE status = CAST(:status AS billings_status)", nativeQuery = true)
    List<Billing> findByStatus(@Param("status") String status);

    @Query(value = "SELECT * FROM billings WHERE renter_id = :renterId AND status = CAST(:status AS billings_status)", nativeQuery = true)
    List<Billing> findByRenterIdAndStatus(@Param("renterId") Long renterId, @Param("status") String status);

    @Query(value = "SELECT * FROM billings WHERE vehicle_id = :vehicleId AND status = CAST(:status AS billings_status)", nativeQuery = true)
    List<Billing> findByVehicleIdAndStatus(@Param("vehicleId") Long vehicleId, @Param("status") String status);
}
