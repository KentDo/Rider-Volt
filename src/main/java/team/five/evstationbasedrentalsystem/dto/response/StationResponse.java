package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Getter;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.entity.Station;

@Getter @Setter
public class StationResponse {
    private Long id;
    private String name;
    private String address;
    private Long staffId;
    private String staffFullName;
    private int totalVehicles;

    public StationResponse(Station station) {
        this.id = station.getId();
        this.name = station.getName();
        this.address = station.getAddress();

        if (station.getStaff() != null) {
            this.staffId = station.getStaff().getId();
            this.staffFullName = station.getStaff().getName();
        }

        this.totalVehicles = station.getVehicles() != null ? station.getVehicles().size() : 0;
    }
}
