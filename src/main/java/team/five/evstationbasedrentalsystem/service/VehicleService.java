package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.VehicleResponse;
import team.five.evstationbasedrentalsystem.dto.VehicleSearchRequest;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    public Page<VehicleResponse> searchVehicles(VehicleSearchRequest request) {
        try {
            // Set default values if null
            if (request.getPage() == null) request.setPage(0);
            if (request.getSize() == null) request.setSize(10);
            if (request.getSortBy() == null) request.setSortBy("vehicleId");
            if (request.getSortDirection() == null) request.setSortDirection("ASC");

            // Create sort direction
            Sort.Direction direction = "DESC".equalsIgnoreCase(request.getSortDirection())
                ? Sort.Direction.DESC : Sort.Direction.ASC;

            // Create pageable with sorting
            Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(direction, request.getSortBy())
            );

            // Search vehicles using repository
            Page<Vehicle> vehicles = vehicleRepository.searchVehicles(
                request.getVehicleType(),
                request.getModel(),
                request.getLicensePlate(),
                request.getStatus(),
                request.getStationId(),
                request.getMinBatteryLevel(),
                request.getMaxPricePerHour(),
                pageable
            );

            // Convert to response DTOs
            return vehicles.map(VehicleResponse::new);
        } catch (Exception e) {
            // Log the error and return empty page
            System.err.println("Error in searchVehicles: " + e.getMessage());
            e.printStackTrace();
            return Page.empty();
        }
    }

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

    public List<VehicleResponse> getVehiclesByStation(Integer stationId) {
        return vehicleRepository.findAvailableVehiclesByStation(stationId)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<VehicleResponse> getVehiclesByStatus(String status) {
        return vehicleRepository.findByStatus(status)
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

    public Optional<VehicleResponse> getVehicleByLicensePlate(String licensePlate) {
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate);
        if (vehicle != null && vehicle.getIsActive()) {
            return Optional.of(new VehicleResponse(vehicle));
        }
        return Optional.empty();
    }

    public List<VehicleResponse> getLowBatteryVehicles(Integer batteryThreshold) {
        return vehicleRepository.findByBatteryLevelLessThanAndIsActiveTrue(batteryThreshold)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }
}
