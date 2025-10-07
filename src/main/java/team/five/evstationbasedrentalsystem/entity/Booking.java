package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "station_id")
    private Station station;

    // ✅ thời gian bắt đầu & kết thúc thuê xe
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // ✅ thông tin duyệt booking (Staff và thời điểm duyệt)
    @ManyToOne
    @JoinColumn(name = "approved_by")
    private Staff approvedBy;

    private LocalDateTime approvalTime;

    // ✅ Ghi chú và ảnh minh chứng
    private String note;
    private String photoUrl;

    // ✅ Liên kết Billing (1–1)
    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Billing billing;

    // ✅ Thời gian tạo booking
    private LocalDateTime bookingTime = LocalDateTime.now();

    // ✅ Trạng thái booking (dùng enum chung trong package enums)
    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    // ✅ Cho service gọi booking.getId()
    public Long getId() {
        return bookingId;
    }
}
