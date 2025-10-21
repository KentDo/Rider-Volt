package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Billing;
import java.util.List;
import java.math.BigDecimal;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {

    // ✅ Tìm theo renter
    List<Billing> findByRenterId(@Param("renterId") Long renterId);

    // ✅ Tìm theo vehicle
    List<Billing> findByVehicleId(@Param("vehicleId") Long vehicleId);

    // Add native query methods that properly handle PostgreSQL enum casting
    @Query(value = "SELECT * FROM billings WHERE status = :status", nativeQuery = true)
    List<Billing> findByStatus(@Param("status") String status);

    @Query(value = "SELECT * FROM billings WHERE renter_id = :renterId AND status = :status", nativeQuery = true)
    List<Billing> findByRenterIdAndStatus(@Param("renterId") Long renterId, @Param("status") String status);

    @Query(value = "SELECT * FROM billings WHERE vehicle_id = :vehicleId AND status = :status", nativeQuery = true)
    List<Billing> findByVehicleIdAndStatus(@Param("vehicleId") Long vehicleId, @Param("status") String status);
}
