package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Vehicle;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Find vehicles by status
    List<Vehicle> findByStatus(String status);

    // Find vehicles by station ID
    List<Vehicle> findByStationId(Integer stationId);

    // Find vehicles by type
    List<Vehicle> findByVehicleType(String vehicleType);

    // Find active vehicles
    List<Vehicle> findByIsActiveTrue();

    // Get available vehicles at a specific station
    @Query("SELECT v FROM Vehicle v WHERE v.stationId = :stationId AND v.status = 'AVAILABLE' AND v.isActive = true")
    List<Vehicle> findAvailableVehiclesByStation(@Param("stationId") Integer stationId);

    // Find vehicles with low battery - CHANGED: now finds vehicles with battery LESS than threshold
    List<Vehicle> findByBatteryLevelLessThanAndIsActiveTrue(Integer batteryLevel);

    // NEW: Find vehicles with high battery - finds vehicles with battery GREATER than or equal to threshold
    List<Vehicle> findByBatteryLevelGreaterThanEqualAndIsActiveTrue(Integer batteryLevel);

    // NEW: Find vehicles with price lower than or equal to max price
    List<Vehicle> findByPricePerHourLessThanEqualAndIsActiveTrue(BigDecimal maxPrice);

    // Find vehicles by model
    List<Vehicle> findByModel(String model);

    // Find vehicles by model and status
    List<Vehicle> findByModelAndStatus(String model, String status);

    // Find available vehicles by model
    @Query("SELECT v FROM Vehicle v WHERE v.model = :model AND v.status = 'AVAILABLE' AND v.isActive = true")
    List<Vehicle> findAvailableVehiclesByModel(@Param("model") String model);
}
