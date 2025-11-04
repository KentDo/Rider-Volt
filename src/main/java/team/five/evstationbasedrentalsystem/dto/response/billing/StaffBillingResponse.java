package team.five.evstationbasedrentalsystem.dto.response.billing;

import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.time.Instant;
import java.time.LocalDate;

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
    private Long modelId;
    private Long stationId;
    private String stationName;
    private Integer rentedDay;
    private Instant bookingTime;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private Instant actualPickupAt;
    private Instant actualReturnAt;
    private String preImage;
    private String finalImage;
    private String contractBeforeImage;
    private String contractAfterImage;
    private BillingStatus status;
    private Double penaltyCost;
    private String note;
    private Long lockedVehicleId;
    private Instant lockExpiredAt;

    public StaffBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterId = billing.getRenter().getId();
        this.renterName = billing.getRenter().getName();
        this.renterEmail = billing.getRenter().getEmail();
        this.modelId = billing.getModelId();
        this.lockedVehicleId = billing.getLockedVehicleId();
        this.lockExpiredAt = billing.getLockExpiredAt();

        if (billing.getVehicle() != null) {
            this.vehicleId = billing.getVehicle().getId();
            this.vehicleModel = billing.getVehicle().getModel().getName();
            this.vehicleLicensePlate = billing.getVehicle().getCode();
            Station station = billing.getVehicle().getStation();
            if (station != null) {
                this.stationId = station.getId();
                this.stationName = station.getName();
            }
        } else {
            this.vehicleId = null;
            this.vehicleModel = null;
            this.vehicleLicensePlate = null;
            this.stationId = billing.getStationId();
            this.stationName = null;
        }

        this.rentedDay = billing.getRentedDay();
        this.bookingTime = billing.getBookingTime();
        this.plannedStartDate = billing.getPlannedStartDate();
        this.plannedEndDate = billing.getPlannedEndDate();
        this.actualPickupAt = billing.getActualPickupAt();
        this.actualReturnAt = billing.getActualReturnAt();
        this.preImage = billing.getPreImage();
        this.finalImage = billing.getFinalImage();
        this.contractBeforeImage = billing.getContractBeforeImage();
        this.contractAfterImage = billing.getContractAfterImage();
        this.status = billing.getStatus();
        this.penaltyCost = billing.getPenaltyCost();
        this.note = billing.getNote();
    }
}
