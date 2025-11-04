package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "billings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Billing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Người thuê xe */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renter_id", nullable = false)
    @JsonIgnoreProperties("billings")
    private Account renter;

    /** Xe được thuê - chỉ gán khi đã thanh toán */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnoreProperties("billings")
    private Vehicle vehicle;

    /** Model ID được đặt - lưu tạm khi chưa thanh toán */
    @NotNull
    @Column(name = "model_id", nullable = false)
    private Long modelId;

    /** Station ID được đặt - lưu tạm khi chưa thanh toán */
    @NotNull
    @Column(name = "station_id", nullable = false)
    private Long stationId;

    /** Xe được lock tạm thời khi tạo payment link */
    @Column(name = "locked_vehicle_id")
    private Long lockedVehicleId;

    /** Thời điểm hết hạn lock xe */
    @Column(name = "lock_expired_at")
    private Instant lockExpiredAt;

    /** Order code của payment link hiện tại */
    @Column(name = "current_order_code")
    private Long currentOrderCode;

    /** Thời điểm hết hạn của payment link hiện tại */
    @Column(name = "payment_expired_at")
    private Instant paymentExpiredAt;

    /** Số ngày thuê (default = 3) */
    @NotNull
    @Column(name = "rented_day")
    @ColumnDefault("3")
    private Integer rentedDay;

    /** Thời điểm đặt xe (default = now()) */
    @NotNull
    @Column(name = "booking_time", nullable = false)
    @ColumnDefault("now()")
    private Instant bookingTime;

    /** Ảnh xe trước khi thuê */
    @Column(name = "pre_image")
    private String preImage;

    /** Ảnh xe sau khi trả */
    @Column(name = "final_image")
    private String finalImage;

    /** Ảnh hợp đồng trước khi ký */
    @Column(name = "contract_before_image")
    private String contractBeforeImage;

    /** Ảnh hợp đồng sau khi ký */
    @Column(name = "contract_after_image")
    private String contractAfterImage;

    /** Tổng tiền thuê */
    @Column(name = "total_price")
    private Double totalPrice;

    /** Tiền phạt (nếu có) */
    @Column(name = "penalty_cost")
    private Double penaltyCost;

    /** Ngày dự kiến nhận xe */
    @Column(name = "planned_start_date")
    private LocalDate plannedStartDate;

    /** Ngày dự kiến trả xe */
    @Column(name = "planned_end_date")
    private LocalDate plannedEndDate;

    /** Thời điểm thực tế nhận xe */
    @Column(name = "actual_pickup_at")
    private Instant actualPickupAt;

    /** Thời điểm thực tế trả xe */
    @Column(name = "actual_return_at")
    private Instant actualReturnAt;

    /** Ghi chú thêm */
    @Column(name = "note")
    private String note;

    /** Trạng thái billing */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BillingStatus status;
}
