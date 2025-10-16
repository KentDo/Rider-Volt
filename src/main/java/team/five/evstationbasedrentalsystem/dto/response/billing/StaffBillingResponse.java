package team.five.evstationbasedrentalsystem.dto.response.billing;

import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Billing;
import java.time.Instant;

@Data
@NoArgsConstructor
public class StaffBillingResponse {
    private Long id;
    private Long renterId;
    private String renterName;
    private String renterEmail;
    private Long vehicleId;
    private String vehicleModel;
    private String vehicleLicensePlate;
    private Integer rentedDay;
    private Instant bookingTime;
    private Instant startTime;
    private Instant endTime;
    private String preImage;
    private String finalImage;
    private String status;

    public StaffBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterId = billing.getRenter().getId();
        this.renterName = billing.getRenter().getName();
        this.renterEmail = billing.getRenter().getEmail();
        this.vehicleId = billing.getVehicle().getId();
        this.vehicleModel = billing.getVehicle().getModel().getName();
        this.vehicleLicensePlate = billing.getVehicle().getLicensePlate();
        this.rentedDay = billing.getRentedDay();
        this.bookingTime = billing.getBookingTime();
        this.startTime = billing.getStartTime();
        this.endTime = billing.getEndTime();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.status = billing.getStatus().toString();
    }
}
