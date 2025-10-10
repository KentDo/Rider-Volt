package team.five.evstationbasedrentalsystem.dto;

import lombok.Data;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;
import java.time.LocalDateTime;

@Data
public class BookingDTO {
    private Long id;
    private Long vehicleId;
    private Long userId;
    private Long stationId;
    private BookingStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String note;
    private String photoUrl;
}