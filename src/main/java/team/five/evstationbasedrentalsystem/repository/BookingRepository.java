package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Booking;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStationId(Long stationId);
    List<Booking> findByStationIdAndStatus(Long stationId, String status);
    boolean existsById(long id);
    Booking findById(long id);

    // Find bookings by vehicle model - FIXED: use vehicle.model path
    @Query("SELECT b FROM Booking b WHERE b.vehicle.model = :model")
    List<Booking> getByModel(@Param("model") String model);

    // Find overlapping bookings for a vehicle WITH BUFFER (1 day before and after)
    @Query("SELECT b FROM Booking b WHERE b.vehicle.vehicleId = :vehicleId " +
           "AND b.status != 'CANCELLED' " +
           "AND b.is_active = true " +
           "AND ((b.startTime <= :endTimeWithBuffer AND b.endTime >= :startTimeWithBuffer))")
    List<Booking> findOverlappingBookingsWithBuffer(@Param("vehicleId") Long vehicleId,
                                                   @Param("startTimeWithBuffer") LocalDateTime startTimeWithBuffer,
                                                   @Param("endTimeWithBuffer") LocalDateTime endTimeWithBuffer);

    // Find active bookings for a vehicle
    @Query("SELECT b FROM Booking b WHERE b.vehicle.vehicleId = :vehicleId " +
           "AND b.status IN ('PENDING', 'CONFIRMED') " +
           "AND b.is_active = true")
    List<Booking> findActiveBookingsByVehicleId(@Param("vehicleId") Long vehicleId);

    // Find short-term bookings that can fit before a long booking (without buffer conflict)
    @Query("SELECT b FROM Booking b WHERE b.vehicle.vehicleId = :vehicleId " +
           "AND b.status != 'CANCELLED' " +
           "AND b.is_active = true " +
           "AND b.endTime <= :beforeDateTime " +
           "ORDER BY b.endTime DESC")
    List<Booking> findBookingsEndingBefore(@Param("vehicleId") Long vehicleId,
                                          @Param("beforeDateTime") LocalDateTime beforeDateTime);
    List<Booking> findByStationId(Long stationId);

    List<Booking> findByStationIdAndStatus(Long stationId, String status);
}