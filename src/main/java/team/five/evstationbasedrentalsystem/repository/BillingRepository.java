package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {

    long countByVehicle_StationAndBookingTimeAfter(Station station, Instant bookingTime);

    // ✅ 1. Lấy danh sách bill theo renter
    List<Billing> findByRenterId(Long renterId);

    // ✅ 2. Lấy danh sách bill theo renter + status
    List<Billing> findByRenterIdAndStatus(Long renterId, BillingStatus status);

    // ✅ 3. Lấy danh sách bill theo status
    List<Billing> findByStatus(BillingStatus status);

    // ✅ 4.1. Tìm một billing theo id và renter (đảm bảo quyền sở hữu)
    Billing findByIdAndRenterId(Long id, Long renterId);

    // ✅ 5. Tổng doanh thu toàn hệ thống
    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) FROM Billing b WHERE b.status = team.five.evstationbasedrentalsystem.enums.BillingStatus.PAYED")
    BigDecimal calculateTotalRevenue();

    // ✅ 6. Doanh thu theo từng trạm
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


    // ✅ 7. Đếm tổng số hóa đơn
    @Query("SELECT COUNT(b) FROM Billing b")
    Long countAllOrders();

    // ✅ 8. Đếm số hóa đơn theo trạng thái
    Long countByStatus(BillingStatus status);

    // ✅ 9. Tổng tiền phạt toàn hệ thống (nếu có penaltyCost)
    @Query("SELECT COALESCE(SUM(b.penaltyCost), 0) FROM Billing b WHERE b.penaltyCost IS NOT NULL")
    BigDecimal calculateTotalPenalty();

    // ✅ 9.1. Billings theo station id (cho staff)
    List<Billing> findByVehicle_Station_Id(Long stationId);

    // ✅ 10. Lịch sử billings (paged + optional filters)
    @Query("""
            SELECT b FROM Billing b
            WHERE b.renter.id = :renterId
                AND b.status IN :allowedStatuses
                    AND (:status IS NULL OR b.status = :status)
                    AND (:from IS NULL OR b.bookingTime >= :from)
                    AND (:to IS NULL OR b.bookingTime <= :to)
        """)
    Page<Billing> searchRenterBillings(
            @Param("renterId") Long renterId,
            @Param("status") BillingStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to,
                        @Param("allowedStatuses") Collection<BillingStatus> allowedStatuses,
            Pageable pageable);

    // ✅ 11. Lịch sử billings đơn giản (không phân trang, không thời gian)
    List<Billing> findByRenterIdAndStatusIn(Long renterId, Collection<BillingStatus> statuses);

    // ✅ 12. Tìm bill PAYED theo phone và station của staff
    @Query("""
        SELECT b FROM Billing b
        WHERE b.status = :status
          AND b.renter.phone = :phone
          AND b.vehicle.station.id = :stationId
        """)
    java.util.List<Billing> findByStatusAndRenterPhoneAndStation(
        @Param("status") BillingStatus status,
        @Param("phone") String phone,
        @Param("stationId") Long stationId
    );
    // ✅ 12a. Tìm tất cả billing theo phone và station của staff (tất cả status)
    @Query("""
        SELECT b FROM Billing b
        WHERE b.renter.phone = :phone
          AND b.vehicle.station.id = :stationId
        ORDER BY b.id DESC
        """)
    java.util.List<Billing> findByRenterPhoneAndStation(
        @Param("phone") String phone,
        @Param("stationId") Long stationId
    );

    // ✅ 12b. Tìm tất cả billing theo email và station của staff (tất cả status)
    @Query("""
        SELECT b FROM Billing b
        WHERE b.renter.email = :email
          AND b.vehicle.station.id = :stationId
        ORDER BY b.id DESC
        """)
    java.util.List<Billing> findByRenterEmailAndStation(
        @Param("email") String email,
        @Param("stationId") Long stationId
    );

    // ✅ 13. Tìm billing theo ID và station ID (cho staff check-in)
    @Query("""
        SELECT b FROM Billing b
        WHERE b.id = :billingId
          AND b.vehicle.station.id = :stationId
        """)
    java.util.Optional<Billing> findByIdAndStationId(
        @Param("billingId") Long billingId,
        @Param("stationId") Long stationId
    );
}
