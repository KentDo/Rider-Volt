package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.StationResponse;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.repository.StationRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StationService {

    @Autowired
    private StationRepository stationRepository;

    public List<StationResponse> getAllStations() {
        return stationRepository.findAll()
                .stream()
                .map(StationResponse::new)
                .collect(Collectors.toList());
    }

    public Optional<StationResponse> getStationById(Long stationId) {
        return stationRepository.findById(stationId)
                .map(StationResponse::new);
    }

    public List<StationResponse> getStationsByStatus(String status) {
        return stationRepository.findByStatus(status)
                .stream()
                .map(StationResponse::new)
                .collect(Collectors.toList());
    }
}
