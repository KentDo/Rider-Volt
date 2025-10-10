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
    @Column(name = "booking_id")
    private Long bookingId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    // ✅ Trạng thái booking (dùng enum chung trong package enums)
    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_type")
    private BookingType bookingType;

    @Column(name = "is_active", nullable = false)
    private boolean is_active;

    @Column(name = "booking_time", nullable = false)
    private final LocalDateTime bookingTime = LocalDateTime.now();

    // ✅ Cho service gọi booking.getId()
    public Long getId() {
        return bookingId;
    }

    public enum BookingType {
        PRE_BOOKED, ON_SPOT
    }

    public Booking(User user, Vehicle vehicle) {
        this.user = user;
        this.vehicle = vehicle;
        this.status = BookingStatus.PENDING;
        this.bookingType = BookingType.ON_SPOT;
        this.is_active = true;
    }
}
