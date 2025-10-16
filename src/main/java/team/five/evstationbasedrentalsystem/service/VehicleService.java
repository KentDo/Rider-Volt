package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleCreateRequest;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.entity.Model;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.ModelRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.repository.StationRepository;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private ModelRepository modelRepository;


    public List<VehicleResponse> getVehiclesByStation(Long stationId) {
        return vehicleRepository.findAvailableVehiclesByStation(stationId, VehicleStatus.AVAILABLE)
            .stream()
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    // Admin methods for vehicle management
    @Transactional
    public VehicleResponse createVehicle(VehicleCreateRequest request, Long stationId) {
        Station station = stationRepository.findById(stationId)
            .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + stationId));

        Model model = modelRepository.findById(request.getModelId())
            .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + request.getModelId()));

        Vehicle vehicle = new Vehicle();
        vehicle.setCode(request.getCode());
        vehicle.setModel(model);
        vehicle.setStation(station);
        vehicle.setStatus(VehicleStatus.AVAILABLE);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(savedVehicle);
    }

    @Transactional
    public VehicleResponse updateVehicle(Long vehicleId, VehicleUpdateRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        // Update vehicle fields
        vehicle.setCode(request.getCode());

        // Update model if provided
        if (request.getModelId() != null) {
            Model model = modelRepository.findById(request.getModelId())
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + request.getModelId()));
            vehicle.setModel(model);
        }

        // Update station if provided
        if (request.getStationId() != null) {
            Station station = stationRepository.findById(request.getStationId())
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + request.getStationId()));
            vehicle.setStation(station);
        }

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(updatedVehicle);
    }

    @Transactional
    public void deleteVehicle(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        // Soft delete
        vehicleRepository.save(vehicle);
    }

    // Staff method for updating vehicle status
    @Transactional
    public VehicleResponse updateVehicleStatus(Long vehicleId, String status) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        try {
            VehicleStatus vehicleStatus = VehicleStatus.valueOf(status.toUpperCase());
            vehicle.setStatus(vehicleStatus);
            Vehicle updatedVehicle = vehicleRepository.save(vehicle);
            return new VehicleResponse(updatedVehicle);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid vehicle status: " + status);
        }
    }

    @Transactional
    public VehicleResponse assignVehicleToStation(Long vehicleId, Long stationId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        Station station = stationRepository.findById(stationId)
            .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + stationId));

        vehicle.setStation(station);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(updatedVehicle);
    }

    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
            .filter(vehicle -> vehicle.getStatus() == VehicleStatus.AVAILABLE) // Only get active vehicles
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public Optional<VehicleResponse> getVehicleById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
            .filter(vehicle -> vehicle.getStatus() == VehicleStatus.AVAILABLE) // Only get active vehicle
            .map(VehicleResponse::new);
    }
}
