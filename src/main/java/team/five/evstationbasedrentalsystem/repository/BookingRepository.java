package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.five.evstationbasedrentalsystem.entity.Booking;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStationId(Long stationId);
    List<Booking> findByStationIdAndStatus(Long stationId, String status);
}