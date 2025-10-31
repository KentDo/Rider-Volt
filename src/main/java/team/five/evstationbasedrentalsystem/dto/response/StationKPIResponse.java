package team.five.evstationbasedrentalsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StationKPIResponse {
    private Long stationId;
    private String stationName;
    private String address;
    private Long totalBookings;
    private Long completedBookings;
    private BigDecimal totalRevenue;
    private Long availableVehicles;
    private Long totalVehicles;
}
