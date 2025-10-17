package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Vehicle;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Get available vehicles at a specific station - using native SQL to handle PostgreSQL enum casting
    @Query(value = "SELECT * FROM vehicles WHERE station_id = :stationId AND status = CAST(:status AS vehicles_status)",
           nativeQuery = true)
    List<Vehicle> findAvailableVehiclesByStation(@Param("stationId") Long stationId, @Param("status") String status);

}
