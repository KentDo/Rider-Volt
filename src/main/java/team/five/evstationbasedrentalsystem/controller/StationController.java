package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.response.StationResponse;
import team.five.evstationbasedrentalsystem.service.StationService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/stations")
@Tag(name = "Station Management", description = "APIs for managing and retrieving station information")
public class StationController {

    @Autowired
    private StationService stationService;

    @GetMapping
    @Operation(summary = "Get all stations", description = "Retrieve all stations in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all stations")
    })
    public ResponseEntity<List<StationResponse>> getAllStations() {
        List<StationResponse> stations = stationService.getAllStations();
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get station by ID", description = "Retrieve a specific station by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the station"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public ResponseEntity<StationResponse> getStationById(
            @Parameter(description = "ID of the station to retrieve")
            @PathVariable Long id) {
        Optional<StationResponse> station = stationService.getStationById(id);
        return station.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get stations by status", description = "Retrieve stations filtered by status (ACTIVE/INACTIVE)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved stations by status")
    })
    public ResponseEntity<List<StationResponse>> getStationsByStatus(
            @Parameter(description = "Status to filter by (ACTIVE or INACTIVE)")
            @PathVariable String status) {
        List<StationResponse> stations = stationService.getStationsByStatus(status.toUpperCase());
        return ResponseEntity.ok(stations);
    }
}
