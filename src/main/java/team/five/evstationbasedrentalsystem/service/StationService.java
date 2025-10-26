package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.StationRequest;
import team.five.evstationbasedrentalsystem.dto.response.StationResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.StationRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StationService {

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private AccountRepository accountRepository;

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

    public StationResponse createStation(StationRequest request) {
        Account staff = accountRepository.findById(request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));

        Station station = new Station();
        station.setName(request.getName());
        station.setAddress(request.getAddress());
        station.setStaff(staff);

        return new StationResponse(stationRepository.save(station));
    }

    public StationResponse updateStation(Long id, StationRequest request) {
        Station station = stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found"));

        Account staff = accountRepository.findById(request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));

        station.setName(request.getName());
        station.setAddress(request.getAddress());
        station.setStaff(staff);

        return new StationResponse(stationRepository.save(station));
    }

    public void deleteStation(Long id) {
        Station station = stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found"));
        stationRepository.delete(station);
    }
    public List<Station> getStationsWithStaff() {
        return stationRepository.findAllWithStaff();
    }

}
