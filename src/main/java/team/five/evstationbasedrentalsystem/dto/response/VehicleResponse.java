package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Getter;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

import java.math.BigDecimal;

@Getter
@Setter
public class VehicleResponse {
    private Long vehicleId;
    private Long stationId;
    private String vehicleType;
    private String model;
    private String licensePlate;
    private VehicleStatus status;
    private BigDecimal pricePerDay;
    private String imageUrl;
    private String stationName;
    private String stationAddress;


    // ✅ Thêm pin
    private Short currentPin;

    public VehicleResponse(Vehicle vehicle) {
        this.vehicleId = vehicle.getId();
        this.stationId = vehicle.getStation() != null ? vehicle.getStation().getId() : null;
        this.model = vehicle.getModel() != null ? vehicle.getModel().getName() : null;
        this.status = vehicle.getStatus();

        // ✅ Lấy pin từ entity
        this.currentPin = vehicle.getCurrentPin();

        if (vehicle.getStation() != null) {
            this.stationName = vehicle.getStation().getName();
            this.stationAddress = vehicle.getStation().getAddress();

        }

        // (Tùy chọn) Nếu Vehicle có ảnh/modelType/pricePerDay thì cũng lấy thêm:
        if (vehicle.getModel() != null) {
            this.pricePerDay = vehicle.getModel().getPricePerDay();
            this.imageUrl = vehicle.getModel().getPhotoUrl();
            this.vehicleType = vehicle.getModel().getType() != null ? vehicle.getModel().getType().name() : null;
        }
    }
}
