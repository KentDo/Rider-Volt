package team.five.evstationbasedrentalsystem.dto.response.billing;

import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import java.time.Instant;

@Data
@NoArgsConstructor
public class RenterBillingResponse {
    private Long id;
    private Long renterId;
    private String renterName;
    private Long vehicleId;
    private String vehicleModel;
    private String vehiclePhotoUrl;
    private Integer rentedDay;
    private Instant bookingTime;
    private Instant startTime;
    private Instant endTime;
    private String preImage;
    private String finalImage;
    private BillingStatus status;

    public RenterBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterId = billing.getRenter().getId();
        this.renterName = billing.getRenter().getName();
        this.vehicleId = billing.getVehicle().getId();
        this.vehicleModel = billing.getVehicle().getModel().getName();
        this.rentedDay = billing.getRentedDay();
        this.bookingTime = billing.getBookingTime();
        this.startTime = billing.getStartTime();
        this.endTime = billing.getEndTime();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.status = billing.getStatus();
    }
}
