package team.five.evstationbasedrentalsystem.service;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleCreateRequest;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.dto.response.vehicle.StationModelAvailabilityResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Model;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.ModelRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.repository.StationRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final StationRepository stationRepository;
    private final ModelRepository modelRepository;
    private final AccountRepository accountRepository;
    private final EntityManager entityManager;


    public List<VehicleResponse> getVehiclesByStation(Long stationId) {
        return vehicleRepository.findByStationId(stationId)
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
    public VehicleResponse updateVehicleStatus(Long vehicleId, VehicleStatus status) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        vehicle.setStatus(status);
        vehicleRepository.save(vehicle);
        return new VehicleResponse(vehicle);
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
            .map(VehicleResponse::new)
            .collect(Collectors.toList());
    }

    public List<StationModelAvailabilityResponse> getModelAvailabilityByStation(Long stationId) {
        stationRepository.findById(stationId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + stationId));

        return vehicleRepository.findModelAvailabilityByStation(stationId, VehicleStatus.AVAILABLE)
                .stream()
                .map(StationModelAvailabilityResponse::new)
                .collect(Collectors.toList());
    }

    public Optional<VehicleResponse> getVehicleById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
            .map(VehicleResponse::new);
    }

    /**
     * Update vehicle status for staff members, ensuring they can only update vehicles in their station
     */
    @Transactional
    public VehicleResponse updateVehicleStatusForStaff(Long vehicleId, VehicleStatus status, Long staffId) {
        // Get the staff member's station
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        // Get the vehicle and check if it belongs to staff's station
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Vehicle not found in staff's station");
        }

        // Update the vehicle status
        vehicle.setStatus(status);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(updatedVehicle);
    }

    /**
     * Get vehicles by status for staff members, only from their station
     */
    public List<VehicleResponse> getVehiclesByStatusForStaff(VehicleStatus status, Long staffId) {
        // Get the staff member's station
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        // Get vehicles by status from staff's station using JPA method
        return vehicleRepository.findByStationIdAndStatus(staffStation.getId(), status)
                .stream()
                .map(VehicleResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Get all vehicles (regardless of status) for staff members within their station
     */
    public List<VehicleResponse> getVehiclesForStaffStation(Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        return vehicleRepository.findByStationId(staffStation.getId()).stream()
                .map(VehicleResponse::new)
                .collect(Collectors.toList());
    }
}
