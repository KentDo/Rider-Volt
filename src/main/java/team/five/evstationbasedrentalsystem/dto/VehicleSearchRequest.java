package team.five.evstationbasedrentalsystem.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class VehicleSearchRequest {
    private String vehicleType;
    private String model;
    private String licensePlate;
    private String status;
    private Integer stationId;
    private Integer minBatteryLevel;
    private BigDecimal maxPricePerHour;
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "vehicleId";
    private String sortDirection = "ASC";
}
