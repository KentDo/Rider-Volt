package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
    @NotNull(message = "Renter cannot be null")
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
    @NotNull(message = "Model ID is required")
    @Positive(message = "Model ID must be positive")
    @Column(name = "model_id", nullable = false)
    private Long modelId;

    /** Station ID được đặt - lưu tạm khi chưa thanh toán */
    @NotNull(message = "Station ID is required")
    @Positive(message = "Station ID must be positive")
    @Column(name = "station_id", nullable = false)
    private Long stationId;

    /** Xe được lock tạm thời khi tạo payment link */
    @Positive(message = "Locked vehicle ID must be positive")
    @Column(name = "locked_vehicle_id")
    private Long lockedVehicleId;

    /** Thời điểm hết hạn lock xe */
    @Future(message = "Lock expired time must be in the future")
    @Column(name = "lock_expired_at")
    private Instant lockExpiredAt;

    /** Order code của payment link hiện tại */
    @Positive(message = "Order code must be positive")
    @Column(name = "current_order_code")
    private Long currentOrderCode;

    /** Thời điểm hết hạn của payment link hiện tại */
    @Future(message = "Payment expired time must be in the future")
    @Column(name = "payment_expired_at")
    private Instant paymentExpiredAt;

    /** Số ngày thuê (default = 3) */
    @NotNull(message = "Rented day is required")
    @Min(value = 1, message = "Rented day must be at least 1")
    @Max(value = 30, message = "Rented day cannot exceed 30")
    @Column(name = "rented_day")
    @ColumnDefault("3")
    private Integer rentedDay;

    /** Thời điểm đặt xe (default = now()) */
    @NotNull(message = "Booking time is required")
    @PastOrPresent(message = "Booking time cannot be in the future")
    @Column(name = "booking_time", nullable = false)
    @ColumnDefault("now()")
    private Instant bookingTime;

    /** Ảnh xe trước khi thuê */
    @Size(max = 255, message = "Pre image URL too long (max 255 characters)")
    @Column(name = "pre_image")
    private String preImage;

    /** Ảnh xe sau khi trả */
    @Size(max = 255, message = "Final image URL too long (max 255 characters)")
    @Column(name = "final_image")
    private String finalImage;

    /** Ảnh hợp đồng trước khi ký */
    @Size(max = 255, message = "Contract before image URL too long (max 255 characters)")
    @Column(name = "contract_before_image")
    private String contractBeforeImage;

    /** Ảnh hợp đồng sau khi ký */
    @Size(max = 255, message = "Contract after image URL too long (max 255 characters)")
    @Column(name = "contract_after_image")
    private String contractAfterImage;

    /** Tổng tiền thuê */
    @PositiveOrZero(message = "Total price must be >= 0")
    @Column(name = "total_price")
    private Double totalPrice;

    /** Tiền phạt (nếu có) */
    @PositiveOrZero(message = "Penalty cost must be >= 0")
    @Column(name = "penalty_cost")
    private Double penaltyCost;

    /** Ngày dự kiến nhận xe */
    @FutureOrPresent(message = "Planned start date must be today or in the future")
    @Column(name = "planned_start_date")
    private LocalDate plannedStartDate;

    /** Ngày dự kiến trả xe */
    @Future(message = "Planned end date must be in the future")
    @Column(name = "planned_end_date")
    private LocalDate plannedEndDate;

    /** Thời điểm thực tế nhận xe */
    @PastOrPresent(message = "Actual pickup time cannot be in the future")
    @Column(name = "actual_pickup_at")
    private Instant actualPickupAt;

    /** Thời điểm thực tế trả xe */
    @PastOrPresent(message = "Actual return time cannot be in the future")
    @Column(name = "actual_return_at")
    private Instant actualReturnAt;

    /** Ghi chú thêm */
    @Size(max = 500, message = "Note cannot exceed 500 characters")
    @Column(name = "note")
    private String note;

    /** Trạng thái billing */
    @NotNull(message = "Billing status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BillingStatus status;
}
