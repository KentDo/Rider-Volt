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
public class RenterBillingResponse {
    private Long id;
    private String renterName;
    private String vehicleLicensePlate;  // ✅ đổi từ vehicleCode
    private Long vehicleId;
    private String vehicleModel;
    private String vehiclePhotoUrl;      // ✅ thêm
    private Long modelId; // ✅ modelId khi chưa gán xe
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
    private Double totalCost;
    private String note;
    private Instant lockExpiredAt;
    private Instant paymentExpiredAt;
    private Long currentOrderCode;

    public RenterBillingResponse(Billing billing) {
        this.id = billing.getId();
        this.renterName = billing.getRenter().getName();
        this.modelId = billing.getModelId(); // ✅ modelId được lưu khi tạo billing
        this.vehicleId = billing.getVehicle() != null ? billing.getVehicle().getId() : null;
        this.lockExpiredAt = billing.getLockExpiredAt();
        this.paymentExpiredAt = billing.getPaymentExpiredAt();
        this.currentOrderCode = billing.getCurrentOrderCode();

        if (billing.getVehicle() != null) {
            this.vehicleLicensePlate = billing.getVehicle().getCode(); // ✅ biển số
            this.vehicleModel = billing.getVehicle().getModel().getName();
            this.vehiclePhotoUrl = billing.getVehicle().getModel().getPhotoUrl();
            Station station = billing.getVehicle().getStation();
            if (station != null) {
                this.stationId = station.getId();
                this.stationName = station.getName();
            }
        } else {
            // Khi chưa có xe, lấy stationId từ billing và tìm station name
            this.stationId = billing.getStationId();
            if (this.stationId != null) {
                // TODO: Có thể cần inject StationRepository để lấy station name
                // Tạm thời để null, sẽ được set khi có xe
                this.stationName = null;
            }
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
        this.totalCost = billing.getTotalPrice();
        this.note = billing.getNote();
    }
}
