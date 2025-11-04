package team.five.evstationbasedrentalsystem.dto.response.billing;

import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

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
    private String vehicleLicensePlate;  // ✅ thêm
    private String vehiclePhotoUrl;      // ✅ thêm
    private BigDecimal pricePerDay;
    private Integer rentedDay;
    private BigDecimal totalCost;
    private Instant bookingTime;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private Instant actualPickupAt;
    private Instant actualReturnAt;
    private String preImage;
    private String finalImage;
    private BillingStatus status;
    private String note;

    public AdminBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterId = billing.getRenter().getId();
        this.renterName = billing.getRenter().getName();
        this.renterEmail = billing.getRenter().getEmail();
        this.renterPhone = billing.getRenter().getPhone();

        if (billing.getVehicle() != null) {
            this.vehicleId = billing.getVehicle().getId();
            if (billing.getVehicle().getModel() != null) {
                this.vehicleModel = billing.getVehicle().getModel().getName();
                this.vehiclePhotoUrl = billing.getVehicle().getModel().getPhotoUrl();
                this.pricePerDay = billing.getVehicle().getModel().getPricePerDay();
            }
            this.vehicleLicensePlate = billing.getVehicle().getCode();
        }

        this.rentedDay = billing.getRentedDay();
        if (billing.getTotalPrice() != null) {
            this.totalCost = BigDecimal.valueOf(billing.getTotalPrice());
            if (this.pricePerDay == null && billing.getRentedDay() != null && billing.getRentedDay() > 0) {
                this.pricePerDay = this.totalCost.divide(BigDecimal.valueOf(billing.getRentedDay()), java.math.RoundingMode.HALF_UP);
            }
        } else if (this.pricePerDay != null && billing.getRentedDay() != null) {
            this.totalCost = this.pricePerDay.multiply(BigDecimal.valueOf(billing.getRentedDay()));
        } else {
            this.totalCost = BigDecimal.ZERO;
        }
        this.bookingTime = billing.getBookingTime();
        this.plannedStartDate = billing.getPlannedStartDate();
        this.plannedEndDate = billing.getPlannedEndDate();
        this.actualPickupAt = billing.getActualPickupAt();
        this.actualReturnAt = billing.getActualReturnAt();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.status = billing.getStatus();
        this.note = billing.getNote();
    }
}
