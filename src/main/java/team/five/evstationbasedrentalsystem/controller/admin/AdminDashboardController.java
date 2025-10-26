package team.five.evstationbasedrentalsystem.controller.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.response.DashboardResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.service.AccountService;
import team.five.evstationbasedrentalsystem.service.StationService;
import team.five.evstationbasedrentalsystem.service.admin.AdminDashboardService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "Thống kê dành cho Admin (doanh thu, số đơn, phương tiện, khách hàng...)")
public class AdminDashboardController {

    private final AccountService accountService;
    private final StationService stationService;
    private final AdminDashboardService adminDashboardService;

    @GetMapping
    @Operation(summary = "Lấy thống kê tổng quan cho Admin",
            description = "Bao gồm: tổng đơn hàng, doanh thu, số đơn đang thuê, tổng phí phạt, số khách hàng và phương tiện.")
    public DashboardResponse getDashboard() {
        return adminDashboardService.getDashboard();
    }

    // ✅ Danh sách khách hàng có rủi ro
    @GetMapping("/customers/risky")
    public ResponseEntity<List<Account>> getRiskyCustomers() {
        return ResponseEntity.ok(accountService.getRiskyCustomers());
    }

    // ✅ Danh sách nhân viên tại các điểm thuê
    @GetMapping("/stations/staff")
    public ResponseEntity<List<Station>> getStationsWithStaff() {
        return ResponseEntity.ok(stationService.getStationsWithStaff());
    }
}
