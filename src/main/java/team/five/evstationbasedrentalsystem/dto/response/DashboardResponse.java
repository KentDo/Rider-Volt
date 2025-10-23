package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Builder;
import lombok.Data;
import team.five.evstationbasedrentalsystem.dto.admin.StationKPIResponse;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class DashboardResponse {
    private Long totalOrders;
    private Long activeOrders;
    private Long completedOrders;
    private Long totalCustomers;
    private Long totalVehicles;
    private BigDecimal totalRevenue;
    private BigDecimal totalPenalty;
    private List<StationKPIResponse> stationPerformance;
}
