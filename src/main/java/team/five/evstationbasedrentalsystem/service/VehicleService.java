package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;


    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findByIsActiveTrue()
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public Optional<VehicleResponse> getVehicleById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
            .filter(vehicle -> vehicle.getIsActive())
            .map(VehicleResponse::new);
    }

    public List<VehicleResponse> getVehiclesByStation(Long stationId) {
        return vehicleRepository.findAvailableVehiclesByStation(stationId, team.five.evstationbasedrentalsystem.enums.VehicleStatus.AVAILABLE)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<VehicleResponse> getVehiclesByStatus(String status) {
        return vehicleRepository.findByStatus(VehicleStatus.AVAILABLE)
            .stream()
            .filter(vehicle -> vehicle.getIsActive())
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<VehicleResponse> getVehiclesByType(String vehicleType) {
        return vehicleRepository.findByVehicleType(vehicleType)
            .stream()
            .filter(vehicle -> vehicle.getIsActive())
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<VehicleResponse> getLowBatteryVehicles(Integer batteryThreshold) {
        return vehicleRepository.findByBatteryLevelLessThanAndIsActiveTrue(batteryThreshold)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<VehicleResponse> getHighBatteryVehicles(Integer batteryThreshold) {
        return vehicleRepository.findByBatteryLevelGreaterThanEqualAndIsActiveTrue(batteryThreshold)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<VehicleResponse> getVehiclesByMaxPrice(BigDecimal maxPrice) {
        return vehicleRepository.findByPricePerDayLessThanEqualAndIsActiveTrue(maxPrice)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }
}
