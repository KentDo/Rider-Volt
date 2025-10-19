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

    // ✅ Tổng doanh thu toàn hệ thống
    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) FROM Billing b WHERE b.status = team.five.evstationbasedrentalsystem.enums.BillingStatus.PAYED")
    BigDecimal calculateTotalRevenue();

    // ✅ Doanh thu theo từng trạm (JOIN qua Booking)
    @Query("""
        SELECT s.id, COALESCE(SUM(b.totalPrice), 0)
        FROM Billing b
        JOIN b.booking bk
        JOIN bk.station s
        WHERE b.status = team.five.evstationbasedrentalsystem.enums.BillingStatus.PAYED
        AND s.id = :stationId
        GROUP BY s.id
    """)
    Object[] calculateRevenueByStation(@Param("stationId") Long stationId);

    // ✅ Native queries
    @Query(value = "SELECT * FROM billings WHERE status = CAST(:status AS billings_status)", nativeQuery = true)
    List<Billing> findByStatus(@Param("status") String status);

    @Query(value = "SELECT * FROM billings WHERE renter_id = :renterId AND status = CAST(:status AS billings_status)", nativeQuery = true)
    List<Billing> findByRenterIdAndStatus(@Param("renterId") Long renterId, @Param("status") String status);

    @Query(value = "SELECT * FROM billings WHERE vehicle_id = :vehicleId AND status = CAST(:status AS billings_status)", nativeQuery = true)
    List<Billing> findByVehicleIdAndStatus(@Param("vehicleId") Long vehicleId, @Param("status") String status);
}
