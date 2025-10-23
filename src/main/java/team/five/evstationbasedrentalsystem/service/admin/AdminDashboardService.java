package team.five.evstationbasedrentalsystem.service.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.response.DashboardResponse;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final BillingRepository billingRepository;
    private final VehicleRepository vehicleRepository;
    private final AccountRepository accountRepository;

    public DashboardResponse getDashboard() {
        Long totalOrders = billingRepository.countAllOrders();
        Long activeOrders = billingRepository.countByStatus(BillingStatus.RENTING);
        Long completedOrders = billingRepository.countByStatus(BillingStatus.PAYED);
        BigDecimal totalRevenue = billingRepository.calculateTotalRevenue();
        BigDecimal totalPenalty = billingRepository.calculateTotalPenalty();

        return DashboardResponse.builder()
                .totalOrders(totalOrders)
                .activeOrders(activeOrders)
                .completedOrders(completedOrders)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .totalPenalty(totalPenalty != null ? totalPenalty : BigDecimal.ZERO)
                .totalCustomers(accountRepository.count())
                .totalVehicles(vehicleRepository.count())
                .build();
    }
}
