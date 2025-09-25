package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    // Find by license plate (exact match)
    Vehicle findByLicensePlate(String licensePlate);

    // Search vehicles with multiple filters - simplified version
    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:vehicleType IS NULL OR v.vehicleType LIKE %:vehicleType%) AND " +
           "(:model IS NULL OR v.model LIKE %:model%) AND " +
           "(:licensePlate IS NULL OR v.licensePlate LIKE %:licensePlate%) AND " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:stationId IS NULL OR v.stationId = :stationId) AND " +
           "(:minBatteryLevel IS NULL OR v.batteryLevel >= :minBatteryLevel) AND " +
           "(:maxPricePerHour IS NULL OR v.pricePerHour <= :maxPricePerHour) AND " +
           "v.isActive = true")
    Page<Vehicle> searchVehicles(
            @Param("vehicleType") String vehicleType,
            @Param("model") String model,
            @Param("licensePlate") String licensePlate,
            @Param("status") String status,
            @Param("stationId") Integer stationId,
            @Param("minBatteryLevel") Integer minBatteryLevel,
            @Param("maxPricePerHour") BigDecimal maxPricePerHour,
            Pageable pageable);

    // Get available vehicles at a specific station
    @Query("SELECT v FROM Vehicle v WHERE v.stationId = :stationId AND v.status = 'AVAILABLE' AND v.isActive = true")
    List<Vehicle> findAvailableVehiclesByStation(@Param("stationId") Integer stationId);

    // Find vehicles with low battery
    List<Vehicle> findByBatteryLevelLessThanAndIsActiveTrue(Integer batteryLevel);
}
