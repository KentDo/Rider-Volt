package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import team.five.evstationbasedrentalsystem.dto.request.ModelRequest;
import team.five.evstationbasedrentalsystem.dto.response.ModelAvailabilityResponse;
import team.five.evstationbasedrentalsystem.dto.response.ModelResponse;
import team.five.evstationbasedrentalsystem.entity.Model;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.ModelRepository;
import team.five.evstationbasedrentalsystem.repository.StationRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModelService {

    private final ModelRepository modelRepository;
    private final VehicleRepository vehicleRepository;
    private final StationRepository stationRepository;
    private final ObjectProvider<CloudinaryService> cloudinaryServiceProvider;

    public List<ModelResponse> getAllModels() {
        return modelRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public ModelResponse getModelById(Long id) {
        return modelRepository.findById(id)
                .map(this::convertToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));
    }

    @Transactional
    public ModelResponse createModel(ModelRequest request, MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model photo file is required");
        }
        CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
        String photoUrl;
        if (cloudinaryService != null) {
            CloudinaryService.UploadResult uploadResult =
                    cloudinaryService.uploadAsset(photo, "model", null, "model_photo");
            photoUrl = uploadResult.secureUrl();
        } else {
            photoUrl = determineFallbackFileName(photo);
        }

        Model model = new Model();
        updateModelFromRequest(model, request);
        model.setPhotoUrl(photoUrl);
        model = modelRepository.save(model);

        return convertToResponse(model);
    }

    @Transactional
    public ModelResponse updateModel(Long id, ModelRequest request, MultipartFile photo) {
        Model model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));

        updateModelFromRequest(model, request);
        model = modelRepository.save(model);

        if (photo != null && !photo.isEmpty()) {
            updateModelPhotoFromFile(model, photo, true);
        }

        return convertToResponse(model);
    }

    @Transactional
    public void deleteModel(Long id) {
        if (!modelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Model not found with id: " + id);
        }
        modelRepository.deleteById(id);
    }

    public boolean checkAvailability(Long modelId, Long stationId) {
        // Verify that both model and station exist
        if (!modelRepository.existsById(modelId)) {
            throw new ResourceNotFoundException("Model not found with id: " + modelId);
        }
        if (!stationRepository.existsById(stationId)) {
            throw new ResourceNotFoundException("Station not found with id: " + stationId);
        }

        // Get available vehicles at the station
        List<Vehicle> availableVehicles = vehicleRepository.findAvailableVehiclesByStation(stationId, "AVAILABLE");

        // Check if any of the available vehicles match the requested model
        return availableVehicles.stream()
                .anyMatch(vehicle -> vehicle.getModel().getId().equals(modelId));
    }

    public List<ModelAvailabilityResponse> getAvailableModelsAtStation(Long stationId) {
        // Verify that station exists
        if (!stationRepository.existsById(stationId)) {
            throw new ResourceNotFoundException("Station not found with id: " + stationId);
        }

        // Reuse existing repository method to get models with available vehicles at the station
        return vehicleRepository.findModelAvailabilityByStation(stationId, team.five.evstationbasedrentalsystem.enums.VehicleStatus.AVAILABLE)
                .stream()
                .map(view -> ModelAvailabilityResponse.builder()
                        .id(view.getModelId())
                        .name(view.getModelName())
                        .pricePerDay(view.getPricePerDay())
                        .photoUrl(view.getPhotoUrl())
                        .type(view.getModelType())
                        .availableCount(view.getAvailableCount())
                        .build())
                .collect(Collectors.toList());
    }

    private void updateModelFromRequest(Model model, ModelRequest request) {
        model.setName(request.getName());
        model.setPricePerDay(request.getPricePerDay());
        model.setType(request.getType());
    }

    private void updateModelPhotoFromFile(Model model, MultipartFile photo, boolean deleteExisting) {
        CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
        if (cloudinaryService != null) {
            if (deleteExisting && StringUtils.hasText(model.getPhotoUrl())) {
                cloudinaryService.deleteAsset(model.getPhotoUrl());
            }
            CloudinaryService.UploadResult uploadResult =
                    cloudinaryService.uploadAsset(photo, "model", model.getId(), "model_photo");
            model.setPhotoUrl(uploadResult.secureUrl());
        } else {
            model.setPhotoUrl(determineFallbackFileName(photo));
        }
        modelRepository.save(model);
    }

    private ModelResponse convertToResponse(Model model) {
        return ModelResponse.builder()
                .id(model.getId())
                .name(model.getName())
                .pricePerDay(model.getPricePerDay())
                .photoUrl(model.getPhotoUrl())
                .type(model.getType())
                .build();
    }

    private String determineFallbackFileName(MultipartFile photo) {
        if (photo == null) {
            return "uploading-" + System.currentTimeMillis();
        }
        String original = photo.getOriginalFilename();
        if (StringUtils.hasText(original)) {
            return original;
        }
        return "uploading-" + System.currentTimeMillis();
    }
}
