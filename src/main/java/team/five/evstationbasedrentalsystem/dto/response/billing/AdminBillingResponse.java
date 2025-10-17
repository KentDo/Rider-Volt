package team.five.evstationbasedrentalsystem.dto.response.billing;

import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
public class AdminBillingResponse {
    private Long id;
    private Long renterId;
    private String renterName;
    private String renterEmail;
    private String renterPhone;
    private Long vehicleId;
    private String vehicleModel;
    private String vehicleLicensePlate;
    private String vehiclePhotoUrl;
    private BigDecimal pricePerDay;
    private Integer rentedDay;
    private BigDecimal totalCost;
    private Instant bookingTime;
    private Instant startTime;
    private Instant endTime;
    private String preImage;
    private String finalImage;
    private BillingStatus status;

    public AdminBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterId = billing.getRenter().getId();
        this.renterName = billing.getRenter().getName();
        this.renterEmail = billing.getRenter().getEmail();
        this.renterPhone = billing.getRenter().getPhone();
        this.vehicleId = billing.getVehicle().getId();
        this.vehicleModel = billing.getVehicle().getModel().getName();
        this.pricePerDay = billing.getVehicle().getModel().getPricePerDay();
        this.rentedDay = billing.getRentedDay();
        this.totalCost = billing.getVehicle().getModel().getPricePerDay().multiply(BigDecimal.valueOf(billing.getRentedDay()));
        this.bookingTime = billing.getBookingTime();
        this.startTime = billing.getStartTime();
        this.endTime = billing.getEndTime();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.status = billing.getStatus();
    }
}
