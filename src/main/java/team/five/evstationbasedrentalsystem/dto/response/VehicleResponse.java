package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Getter;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import java.math.BigDecimal;

@Getter @Setter
public class VehicleResponse {
    private Long vehicleId;
    private Integer stationId;
    private String vehicleType;
    private String model;
    private String licensePlate;
    private Integer batteryLevel;
    private String status;
    private BigDecimal pricePerDate;
    private BigDecimal pricePerDay;
    private Boolean isActive;

    public VehicleResponse(Vehicle vehicle) {
        this.vehicleId = vehicle.getVehicleId();
        this.stationId = vehicle.getStationId();
        this.vehicleType = vehicle.getVehicleType();
        this.model = vehicle.getModel();
        this.licensePlate = vehicle.getLicensePlate();
        this.batteryLevel = vehicle.getBatteryLevel();
        this.status = vehicle.getStatus();
        this.pricePerDay = vehicle.getPricePerDay();
        this.pricePerDay = vehicle.getPricePerDay();
        this.isActive = vehicle.getIsActive();
    }
}
