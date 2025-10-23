package team.five.evstationbasedrentalsystem.controller.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
;
import team.five.evstationbasedrentalsystem.dto.response.DashboardResponse;
import team.five.evstationbasedrentalsystem.service.admin.AdminDashboardService;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "Thống kê dành cho Admin (doanh thu, số đơn, phương tiện, khách hàng...)")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping
    @Operation(summary = "Lấy thống kê tổng quan cho Admin",
            description = "Bao gồm: tổng đơn hàng, doanh thu, số đơn đang thuê, tổng phí phạt, số khách hàng và phương tiện.")
    public DashboardResponse getDashboard() {
        return adminDashboardService.getDashboard();
    }
}
