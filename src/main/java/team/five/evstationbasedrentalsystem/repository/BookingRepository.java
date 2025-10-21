package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Long countByStatus(BookingStatus status);
    Long countByStationIdAndStatus(Long stationId, BookingStatus status);
    List<Booking> findByStationId(Long stationId);
}
