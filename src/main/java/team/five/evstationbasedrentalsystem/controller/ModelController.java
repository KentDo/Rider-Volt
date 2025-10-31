package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import team.five.evstationbasedrentalsystem.dto.request.ModelRequest;
import team.five.evstationbasedrentalsystem.dto.response.ModelAvailabilityResponse;
import team.five.evstationbasedrentalsystem.dto.response.ModelResponse;
import team.five.evstationbasedrentalsystem.enums.ModelType;
import team.five.evstationbasedrentalsystem.service.ModelService;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Public Vehicle", description = "🚗 Public vehicle information APIs")
public class ModelController {

    private final ModelService modelService;

    // Public endpoint accessible to all users including renters
    @GetMapping("/models")
    @Operation(summary = "Get all models", description = "Retrieve all vehicle models in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all models")
    })
    public ResponseEntity<List<ModelResponse>> getAllModels() {
        return ResponseEntity.ok(modelService.getAllModels());
    }

    // Public endpoint accessible to all users including renters
    @GetMapping("/models/{id}")
    @Operation(summary = "Get model by ID", description = "Retrieve a specific vehicle model by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the model"),
            @ApiResponse(responseCode = "404", description = "Model not found")
    })
    public ResponseEntity<ModelResponse> getModelById(
            @Parameter(description = "ID of the model to retrieve", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(modelService.getModelById(id));
    }

    // Admin-only endpoint to create a new model with image upload support
    @PostMapping(value = "/admin/models", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new model", description = "Create a new vehicle model (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Model created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    public ResponseEntity<ModelResponse> createModelWithUpload(
            @Parameter(description = "Model name", required = true, example = "VinFast VF3")
            @RequestParam("name") String name,
            @Parameter(description = "Price per day", required = true, example = "150000")
            @RequestParam("pricePerDay") BigDecimal pricePerDay,
            @Parameter(description = "Vehicle type", required = true, example = "CAR")
            @RequestParam("type") ModelType type,
            @RequestPart(value = "photo") MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model photo file is required");
        }
        ModelRequest request = buildAndValidateRequest(name, pricePerDay, type);
        ModelResponse response = modelService.createModel(request, photo);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Admin-only endpoint to update an existing model with optional image upload
    @PutMapping(value = "/admin/models/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update model", description = "Update an existing vehicle model (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Model updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Model not found")
    })
    public ResponseEntity<ModelResponse> updateModelWithUpload(
            @Parameter(description = "ID of the model to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "Model name", required = true, example = "VinFast VF3")
            @RequestParam("name") String name,
            @Parameter(description = "Price per day", required = true, example = "150000")
            @RequestParam("pricePerDay") BigDecimal pricePerDay,
            @Parameter(description = "Vehicle type", required = true, example = "CAR")
            @RequestParam("type") ModelType type,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        ModelRequest request = buildAndValidateRequest(name, pricePerDay, type);
        ModelResponse response = modelService.updateModel(id, request, photo);
        return ResponseEntity.ok(response);
    }


    // Admin-only endpoint to delete a model
    @DeleteMapping("/admin/models/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete model", description = "Delete a vehicle model (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Model deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Model not found")
    })
    public ResponseEntity<Void> deleteModel(
            @Parameter(description = "ID of the model to delete", required = true)
            @PathVariable Long id) {
        modelService.deleteModel(id);
        return ResponseEntity.noContent().build();
    }

    // Public endpoint to check vehicle availability for a specific model at a station
    @GetMapping("/models/availability")
    @Operation(summary = "Check vehicle availability", description = "Check if there are any available vehicles of a specific model at a specific station")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully checked availability"),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "404", description = "Model or station not found")
    })
    public ResponseEntity<Boolean> checkModelAvailability(
            @Parameter(description = "ID of the model to check", required = true)
            @RequestParam Long model,
            @Parameter(description = "ID of the station to check", required = true)
            @RequestParam Long station) {
        return ResponseEntity.ok(modelService.checkAvailability(model, station));
    }

    // Public endpoint to get all models with available vehicles at a specific station
    @GetMapping("/stations/{stationId}/models/available")
    @Operation(summary = "Get available models at station", description = "Retrieve all models that have at least one available vehicle at the specified station with available count")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved available models with count"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public ResponseEntity<List<ModelAvailabilityResponse>> getAvailableModelsAtStation(
            @Parameter(description = "ID of the station to check for available models", required = true)
            @PathVariable Long stationId) {
        return ResponseEntity.ok(modelService.getAvailableModelsAtStation(stationId));
    }

    private ModelRequest buildAndValidateRequest(String name, BigDecimal pricePerDay, ModelType type) {
        if (!StringUtils.hasText(name)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model name is required");
        }
        if (pricePerDay == null || pricePerDay.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price per day must be positive");
        }
        if (type == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicle type is required");
        }
        return new ModelRequest(name.trim(), pricePerDay, type);
    }

}
