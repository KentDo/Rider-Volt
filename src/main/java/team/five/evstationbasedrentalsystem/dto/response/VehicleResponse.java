package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Getter;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import java.math.BigDecimal;

@Getter
@Setter
public class VehicleResponse {
    private Long vehicleId;
    private Long stationId;           // ✅ đổi từ Integer → Long (trùng với kiểu trong Station)
    private String vehicleType;
    private String model;
    private String licensePlate;
    private Integer batteryLevel;
    private String status;            // status hiển thị dạng chữ (AVAILABLE, RENTED,...)
    private BigDecimal pricePerHour;
    private Boolean isActive;
    private BigDecimal pricePerDay;
    private String imageUrl;

    public VehicleResponse(Vehicle vehicle) {
        this.vehicleId = vehicle.getId();
        this.stationId = vehicle.getStation() != null ? vehicle.getStation().getId() : null;  // ✅ fix type mismatch
        this.vehicleType = vehicle.getVehicleType();
        this.model = vehicle.getModel();
        this.licensePlate = vehicle.getLicensePlate();
        this.batteryLevel = vehicle.getBatteryLevel();
        this.status = vehicle.getStatus() != null ? vehicle.getStatus().name() : null;       // ✅ convert enum → string
        this.pricePerHour = vehicle.getPricePerHour();
        this.isActive = vehicle.getIsActive();
        this.pricePerDay = vehicle.getPricePerDay();
        this.imageUrl = vehicle.getPhotoUrl();
    }
}
