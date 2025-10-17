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
    private String renterName;
    private String vehicleCode;
    private String vehicleModel;
    private Integer rentedDay;
    private Instant bookingTime;
    private Instant startDay;
    private Instant endDay;
    private String preImage;
    private String finalImage;
    private BillingStatus status;
    private Double totalCost;

    public RenterBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterName = billing.getRenter().getName();
        this.vehicleCode = billing.getVehicle().getCode();
        this.vehicleModel = billing.getVehicle().getModel().getName();
        this.rentedDay = billing.getRentedDay();
        this.bookingTime = billing.getBookingTime();
        this.startDay = billing.getStartDay();
        this.endDay = billing.getEndDay();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.status = billing.getStatus();
        this.totalCost = billing.getTotalPrice();
    }
}