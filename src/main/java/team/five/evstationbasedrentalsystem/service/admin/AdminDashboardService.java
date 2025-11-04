package team.five.evstationbasedrentalsystem.service.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.response.DashboardResponse;
import team.five.evstationbasedrentalsystem.entity.DashboardSummary;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.DashboardSummaryRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final BillingRepository billingRepository;
    private final VehicleRepository vehicleRepository;
    private final AccountRepository accountRepository;
    private final DashboardSummaryRepository dashboardSummaryRepository;

    public DashboardResponse getDashboard() {
        DashboardSummary summary = dashboardSummaryRepository.findTopByOrderByLastUpdatedDesc()
                .orElse(null);

        Long totalOrders = summary != null ? summary.getTotalOrders() : null;
        Long activeOrders = summary != null ? summary.getTotalRentalsInProgress() : null;
        BigDecimal totalRevenue = summary != null ? summary.getTotalRevenue() : null;
        BigDecimal totalPenalty = summary != null ? summary.getTotalPenaltyCost() : null;
        Long totalCustomers = summary != null ? summary.getTotalCustomers() : null;
        Long totalVehicles = summary != null ? summary.getTotalVehicles() : null;

        if (totalOrders == null) {
            totalOrders = billingRepository.countAllOrders();
        }
        if (activeOrders == null) {
            activeOrders = billingRepository.countByStatus(BillingStatus.RENTING);
        }
        if (totalRevenue == null) {
            totalRevenue = billingRepository.calculateTotalRevenue();
        }
        if (totalPenalty == null) {
            totalPenalty = billingRepository.calculateTotalPenalty();
        }
        if (totalCustomers == null) {
            totalCustomers = accountRepository.count();
        }
        if (totalVehicles == null) {
            totalVehicles = vehicleRepository.count();
        }

        Long completedOrders = billingRepository.countByStatus(BillingStatus.PAYED);

        return DashboardResponse.builder()
                .totalOrders(defaultLong(totalOrders))
                .activeOrders(defaultLong(activeOrders))
                .completedOrders(defaultLong(completedOrders))
                .totalRevenue(defaultBigDecimal(totalRevenue))
                .totalPenalty(defaultBigDecimal(totalPenalty))
                .totalCustomers(defaultLong(totalCustomers))
                .totalVehicles(defaultLong(totalVehicles))
                .build();
    }

    private static Long defaultLong(Long value) {
        return value != null ? value : 0L;
    }

    private static BigDecimal defaultBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
