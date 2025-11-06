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
        return vehicleRepository.findAvailableVehiclesByStation(stationId, VehicleStatus.AVAILABLE.name())
                .stream()
                .map(VehicleResponse::new)
                .collect(Collectors.toList());
    }

    // ✅ CREATE VEHICLE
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

        // ✅ Thêm pin nếu người dùng nhập (nếu null → mặc định 100)
        if (request.getCurrentPin() != null) {
            vehicle.setCurrentPin(request.getCurrentPin());
        } else {
            vehicle.setCurrentPin((short) 100);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(savedVehicle);
    }

    // ✅ UPDATE VEHICLE
    @Transactional
    public VehicleResponse updateVehicle(Long vehicleId, VehicleUpdateRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        VehicleStatus status = vehicle.getStatus();

        // 🔒 Chặn các thao tác không hợp lệ tùy theo trạng thái xe
        if (status == VehicleStatus.BOOKED || status == VehicleStatus.RENTED || status == VehicleStatus.RESERVED) {
            // 🚫 Không cho phép đổi trạm hoặc biển số khi xe đang được đặt, thuê hoặc giữ chỗ
            if (request.getStationId() != null || (request.getCode() != null && !request.getCode().isBlank())) {
                throw new IllegalStateException("Cannot update station or code while vehicle is booked, rented or reserved.");
            }
        } else if (status == VehicleStatus.MAINTENANCE) {
            // 🚫 Xe đang bảo trì: không đổi biển số
            if (request.getCode() != null && !request.getCode().isBlank()) {
                throw new IllegalStateException("Cannot update vehicle code while under maintenance.");
            }
        }

        // ✅ Cập nhật biển số
        if (request.getCode() != null && !request.getCode().isBlank()) {
            vehicle.setCode(request.getCode());
        }

        // ✅ Cập nhật trạm
        if (request.getStationId() != null) {
            Station station = stationRepository.findById(request.getStationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + request.getStationId()));
            vehicle.setStation(station);
        }

        // ✅ Cập nhật pin
        if (request.getCurrentPin() != null) {
            vehicle.setCurrentPin(request.getCurrentPin());
        }

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(updatedVehicle);
    }



    // ✅ DELETE (soft delete)
    @Transactional
    public void deleteVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }
        vehicleRepository.deleteById(vehicleId);
    }


    // ✅ UPDATE STATUS (Admin / Staff)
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
                .filter(vehicle -> vehicle.getStatus() == VehicleStatus.AVAILABLE)
                .map(VehicleResponse::new)
                .collect(Collectors.toList());
    }

    public Optional<VehicleResponse> getVehicleById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .filter(vehicle -> vehicle.getStatus() == VehicleStatus.AVAILABLE)
                .map(VehicleResponse::new);
    }

    // ✅ STAFF: Update status in own station
    @Transactional
    public VehicleResponse updateVehicleStatusForStaff(Long vehicleId, VehicleStatus status, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getStation().getId().equals(staffStation.getId())) {
            throw new ResourceNotFoundException("Vehicle not found in staff's station");
        }

        vehicle.setStatus(status);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return new VehicleResponse(updatedVehicle);
    }

    // ✅ STAFF: Get vehicles by status
    public List<VehicleResponse> getVehiclesByStatusForStaff(VehicleStatus status, Long staffId) {
        Account staffAccount = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        Station staffStation = staffAccount.getStation();
        if (staffStation == null) {
            throw new ResourceNotFoundException("Staff is not assigned to any station");
        }

        return vehicleRepository.findByStationIdAndStatus(staffStation.getId(), status)
                .stream()
                .map(VehicleResponse::new)
                .collect(Collectors.toList());
    }



    public List<StationModelAvailabilityResponse> getModelAvailabilityByStation(Long stationId) {
        // ✅ Kiểm tra trạm tồn tại
        stationRepository.findById(stationId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + stationId));

        // ✅ Gọi query từ VehicleRepository
        return vehicleRepository.findModelAvailabilityByStation(stationId, VehicleStatus.AVAILABLE)
                .stream()
                .map(StationModelAvailabilityResponse::new)
                .collect(Collectors.toList());
    }
    public List<VehicleResponse> getVehiclesForStaffStation(Long staffId) {
        Account staff = accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        Station station = staff.getStation();
        if (station == null)
            throw new ResourceNotFoundException("Staff not assigned to any station");
        return vehicleRepository.findByStationId(station.getId())
                .stream()
                .map(VehicleResponse::new)
                .toList();
    }


}
