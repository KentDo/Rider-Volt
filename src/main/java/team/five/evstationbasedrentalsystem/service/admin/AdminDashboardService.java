package team.five.evstationbasedrentalsystem.service.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.admin.DashboardResponse;
import team.five.evstationbasedrentalsystem.dto.admin.StationKPIResponse;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.repository.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final VehicleRepository vehicleRepository;
    private final BookingRepository bookingRepository;
    private final AccountRepository   userRepository;
    private final StationRepository stationRepository;
    private final BillingRepository billingRepository;

    public DashboardResponse getDashboard() {
        Long totalVehicles = vehicleRepository.count();
        Long availableVehicles = vehicleRepository.countByStatus(VehicleStatus.AVAILABLE);
        Long activeRentals = bookingRepository.countByStatus(BookingStatus.APPROVED);
        BigDecimal totalRevenue = billingRepository.calculateTotalRevenue();
        Long totalCustomers = userRepository.countByStatus(AccountStatus.ACTIVE);
        Long totalStations = stationRepository.count();

        List<StationKPIResponse> stationPerformance = getStationPerformance();

        return DashboardResponse.builder()
                .totalVehicles(totalVehicles)
                .availableVehicles(availableVehicles)
                .activeRentals(activeRentals)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .totalCustomers(totalCustomers)
                .totalStations(totalStations)
                .stationPerformance(stationPerformance)
                .build();
    }

    private List<StationKPIResponse> getStationPerformance() {
        List<Station> stations = stationRepository.findAll();
        List<StationKPIResponse> performance = new ArrayList<>();

        for (Station station : stations) {
            Long totalBookings = (long) bookingRepository.findByStationId(station.getId()).size();
            Long completedBookings = bookingRepository.countByStationIdAndStatus(station.getId(), BookingStatus.COMPLETED);


            Object[] revenueData = billingRepository.calculateRevenueByStation(station.getId());
            BigDecimal totalRevenue = BigDecimal.ZERO;
            if (revenueData != null && revenueData.length > 1 && revenueData[1] != null) {
                totalRevenue = (BigDecimal) revenueData[1];
            }


            Long availableVehicles = (long) vehicleRepository.findByStationIdAndStatus(station.getId(), VehicleStatus.AVAILABLE).size();
            Long totalVehicles = vehicleRepository.countByStationId(station.getId());

            performance.add(StationKPIResponse.builder()
                    .stationId(station.getId())
                    .stationName(station.getName())
                    .address(station.getAddress())
                    .totalBookings(totalBookings)
                    .completedBookings(completedBookings)
                    .totalRevenue(totalRevenue)
                    .availableVehicles(availableVehicles)
                    .totalVehicles(totalVehicles)
                    .build());
        }

        return performance;
    }
}
