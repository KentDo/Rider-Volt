package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.repository.projection.StationModelAvailabilityView;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStationIdAndStatus(Long stationId, VehicleStatus status);
    List<Vehicle> findByStationId(Long stationId);
    List<Vehicle> findByModelId(Long modelId); // Thêm method để tìm xe theo model
    Long countByStationId(Long stationId);

    Long countByStatus(VehicleStatus status);

    // Get available vehicles at a specific station - using native SQL to handle PostgreSQL enum casting
    @Query(value = "SELECT * FROM vehicles WHERE station_id = :stationId AND CAST(status AS text) = :status",
            nativeQuery = true)
    List<Vehicle> findAvailableVehiclesByStation(@Param("stationId") Long stationId, @Param("status") String status);

    // Native query to find vehicle by station, model and status
    @Query(value = "SELECT * FROM vehicles WHERE station_id = :stationId AND model_id = :modelId AND CAST(status AS text) = :status ORDER BY id LIMIT 1",
            nativeQuery = true)
    Vehicle findByStationIdAndModelIdAndStatus(@Param("stationId") Long stationId, @Param("modelId") Long modelId, @Param("status") String status);

    // Native query to find list of vehicles by station, model and status
    @Query(value = "SELECT * FROM vehicles WHERE station_id = :stationId AND model_id = :modelId AND CAST(status AS text) = ANY(:statusList)",
            nativeQuery = true)
    List<Vehicle> findByStationIdAndModelIdAndStatusList(@Param("stationId") Long stationId, @Param("modelId") Long modelId, @Param("statusList") String[] statusList);

    // JPA method to get vehicles by station and status for staff

    @Query("""
            SELECT v.model.id AS modelId,
                   v.model.name AS modelName,
                   v.model.pricePerDay AS pricePerDay,
                   v.model.photoUrl AS photoUrl,
                   v.model.type AS modelType,
                   COUNT(v) AS availableCount
            FROM Vehicle v
            WHERE v.station.id = :stationId
              AND v.status = :status
            GROUP BY v.model.id, v.model.name, v.model.pricePerDay, v.model.photoUrl, v.model.type
            ORDER BY v.model.name
            """)
    List<StationModelAvailabilityView> findModelAvailabilityByStation(
            @Param("stationId") Long stationId,
            @Param("status") VehicleStatus status
    );
}
