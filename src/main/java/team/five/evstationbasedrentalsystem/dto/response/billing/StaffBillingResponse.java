package team.five.evstationbasedrentalsystem.dto.response.billing;

import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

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
    private Integer rentedDay;
    private Instant bookingTime;
    private Instant startTime;
    private Instant endTime;
    private String preImage;
    private String finalImage;
    private BillingStatus status;
    private Double penaltyCost;
    private String note; // optional message sent to renter, not persisted

    public StaffBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterId = billing.getRenter().getId();
        this.renterName = billing.getRenter().getName();
        this.renterEmail = billing.getRenter().getEmail();
        this.vehicleId = billing.getVehicle().getId();
        this.vehicleModel = billing.getVehicle().getModel().getName();
        this.rentedDay = billing.getRentedDay();
        this.bookingTime = billing.getBookingTime();
        this.startTime = billing.getStartDay();
        this.endTime = billing.getEndDay();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.status = billing.getStatus();
        this.penaltyCost = billing.getPenaltyCost();
    }
}
