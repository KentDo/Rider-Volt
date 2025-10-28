package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.StationRequest;
import team.five.evstationbasedrentalsystem.dto.response.StationResponse;
import team.five.evstationbasedrentalsystem.dto.response.vehicle.StationModelAvailabilityResponse;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.service.StationService;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@Tag(name = "Public Station", description = "🏢 Public station information APIs")
public class StationController {

    @Autowired
    private StationService stationService;

    @Autowired
    private VehicleService vehicleService;

    @GetMapping("/stations")
    @Operation(summary = "Get all stations", description = "Retrieve all stations in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all stations")
    })
    public ResponseEntity<List<StationResponse>> getAllStations() {
        List<StationResponse> stations = stationService.getAllStations();
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/stations/{id}")
    @Operation(summary = "Get station by ID", description = "Retrieve a specific station by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the station"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public ResponseEntity<StationResponse> getStationById(
            @Parameter(description = "ID of the station to retrieve", required = true)
            @PathVariable Long id) {
        Optional<StationResponse> station = stationService.getStationById(id);
        return station.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stations/{id}/models/availability")
    @Operation(summary = "Get station model availability", description = "List models at a station together with the number of available vehicles for each model")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved model availability"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public ResponseEntity<List<StationModelAvailabilityResponse>> getStationModelAvailability(
            @Parameter(description = "ID of the station to check availability for", required = true)
            @PathVariable Long id) {
        List<StationModelAvailabilityResponse> availability = vehicleService.getModelAvailabilityByStation(id);
        return ResponseEntity.ok(availability);
    }

    // Admin endpoints
    @PostMapping("/admin/stations")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new station", description = "Create a new station (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created the station"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    public ResponseEntity<StationResponse> createStation(
            @Parameter(description = "Station details", required = true)
            @Valid @RequestBody StationRequest request) {
        return ResponseEntity.ok(stationService.createStation(request));
    }

    @PutMapping("/admin/stations/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update station", description = "Update an existing station (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the station"),
            @ApiResponse(responseCode = "404", description = "Station not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    public ResponseEntity<StationResponse> updateStation(
            @Parameter(description = "ID of the station to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated station details", required = true)
            @Valid @RequestBody StationRequest request) {
        return ResponseEntity.ok(stationService.updateStation(id, request));
    }

    @DeleteMapping("/admin/stations/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete station", description = "Delete an existing station (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted the station"),
            @ApiResponse(responseCode = "404", description = "Station not found"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    public ResponseEntity<Void> deleteStation(
            @Parameter(description = "ID of the station to delete", required = true)
            @PathVariable Long id) {
        stationService.deleteStation(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/admin/stations/staff")
    public ResponseEntity<List<Station>> getStationStaff() {
        return ResponseEntity.ok(stationService.getStationsWithStaff());
    }

}
