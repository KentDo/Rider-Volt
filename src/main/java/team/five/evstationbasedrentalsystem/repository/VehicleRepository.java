package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Find vehicles by status
    List<Vehicle> findByStatus(VehicleStatus status);

    // ✅ Find vehicles by Station (dựa theo station.stationId)
    @Query("SELECT v FROM Vehicle v WHERE v.station.id = :stationId")
    List<Vehicle> findByStationId(@Param("stationId") Long stationId);

    // Find vehicles by type
    List<Vehicle> findByVehicleType(String vehicleType);

    // Find active vehicles
    List<Vehicle> findByIsActiveTrue();

    // ✅ Get available vehicles at a specific station (đã sửa v.stationId → v.station.stationId)
    @Query("SELECT v FROM Vehicle v WHERE v.station.id = :stationId AND v.status = :status AND v.isActive = true")
    List<Vehicle> findAvailableVehiclesByStation(@Param("stationId") Long stationId, @Param("status")VehicleStatus status);

    // Find vehicles with low battery
    List<Vehicle> findByBatteryLevelLessThanAndIsActiveTrue(Integer batteryLevel);

    // Find vehicles with high battery
    List<Vehicle> findByBatteryLevelGreaterThanEqualAndIsActiveTrue(Integer batteryLevel);

    // NEW: Find vehicles with price lower than or equal to max price
    List<Vehicle> findByPricePerDayLessThanEqualAndIsActiveTrue(BigDecimal maxPrice);
    // Find vehicles with price per day lower than or equal to max price
    @Query("SELECT v FROM Vehicle v WHERE v.pricePerDay <= :maxPrice AND v.isActive = true")
    List<Vehicle> findVehiclesByPricePerDayLessThanEqual(@Param("maxPrice") BigDecimal maxPrice);

    // Find vehicles by model
    List<Vehicle> findByModel(String model);

    // Find vehicles by model and status
    List<Vehicle> findByModelAndStatus(String model, VehicleStatus status);

    // Find available vehicles by model
    @Query("SELECT v FROM Vehicle v WHERE v.model = :model AND v.status = 'AVAILABLE' AND v.isActive = true")
    List<Vehicle> findAvailableVehiclesByModel(@Param("model") String model);
}
