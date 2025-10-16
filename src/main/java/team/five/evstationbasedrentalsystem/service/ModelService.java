package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.dto.request.ModelRequest;
import team.five.evstationbasedrentalsystem.dto.response.ModelResponse;
import team.five.evstationbasedrentalsystem.entity.Model;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.ModelRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModelService {

    private final ModelRepository modelRepository;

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
    public ModelResponse createModel(ModelRequest request) {
        Model model = new Model();
        updateModelFromRequest(model, request);
        return convertToResponse(modelRepository.save(model));
    }

    @Transactional
    public ModelResponse updateModel(Long id, ModelRequest request) {
        Model model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));

        updateModelFromRequest(model, request);
        return convertToResponse(modelRepository.save(model));
    }

    @Transactional
    public void deleteModel(Long id) {
        if (!modelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Model not found with id: " + id);
        }
        modelRepository.deleteById(id);
    }

    private void updateModelFromRequest(Model model, ModelRequest request) {
        model.setName(request.getName());
        model.setPricePerDay(request.getPricePerDay());
        model.setPhotoUrl(request.getPhotoUrl());
        model.setType(request.getType());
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
}
