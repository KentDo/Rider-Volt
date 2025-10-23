package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {

    // ✅ 1. Lấy danh sách bill theo renter
    List<Billing> findByRenterId(Long renterId);

    // ✅ 2. Lấy danh sách bill theo renter + status
    List<Billing> findByRenterIdAndStatus(Long renterId, BillingStatus status);

    // ✅ 3. Lấy danh sách bill theo status
    List<Billing> findByStatus(BillingStatus status);

    // ✅ 4. Tổng doanh thu toàn hệ thống
    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) FROM Billing b WHERE b.status = team.five.evstationbasedrentalsystem.enums.BillingStatus.PAYED")
    BigDecimal calculateTotalRevenue();

    // ✅ 5. Doanh thu theo từng trạm
    @Query("""
    SELECT s.id, s.name, COALESCE(SUM(b.totalPrice), 0)
    FROM Billing b
    JOIN b.vehicle v
    JOIN v.station s
    WHERE b.status = team.five.evstationbasedrentalsystem.enums.BillingStatus.PAYED
    AND s.id = :stationId
    GROUP BY s.id, s.name
""")
    Object[] calculateRevenueByStation(@Param("stationId") Long stationId);


    // ✅ 6. Đếm tổng số hóa đơn
    @Query("SELECT COUNT(b) FROM Billing b")
    Long countAllOrders();

    // ✅ 7. Đếm số hóa đơn theo trạng thái
    Long countByStatus(BillingStatus status);

    // ✅ 8. Tổng tiền phạt toàn hệ thống (nếu có penaltyCost)
    @Query("SELECT COALESCE(SUM(b.penaltyCost), 0) FROM Billing b WHERE b.penaltyCost IS NOT NULL")
    BigDecimal calculateTotalPenalty();
}
