package team.five.evstationbasedrentalsystem.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private Long totalVehicles;
    private Long availableVehicles;
    private Long activeRentals;
    private BigDecimal totalRevenue;
    private Long totalCustomers;
    private Long totalStations;

    private List<StationKPIResponse> stationPerformance;
}
