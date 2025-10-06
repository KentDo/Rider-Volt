package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Getter;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.entity.Station;

import java.math.BigDecimal;

@Getter @Setter
public class StationResponse {
    private Long stationId;
    private String stationName;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String status;
    private String staffInChargeName;
    private Long staffInChargeId;
    private Boolean isActive;

    public StationResponse(Station station) {
        this.stationId = station.getStationId();
        this.stationName = station.getStationName();
        this.address = station.getAddress();
        this.latitude = station.getLatitude();
        this.longitude = station.getLongitude();
        this.status = station.getStatus();
        this.isActive = station.getIsActive();

        if (station.getStaffInCharge() != null) {
            this.staffInChargeId = station.getStaffInCharge().getId();
            this.staffInChargeName = station.getStaffInCharge().getFullName();
        }
    }
}
