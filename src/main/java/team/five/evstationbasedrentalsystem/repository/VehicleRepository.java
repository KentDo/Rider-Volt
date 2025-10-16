package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Get available vehicles at a specific station
    @Query("SELECT v FROM Vehicle v WHERE v.station.id = :stationId AND v.status = :status ")
    List<Vehicle> findAvailableVehiclesByStation(@Param("stationId") Long stationId, @Param("status")VehicleStatus status);

}
