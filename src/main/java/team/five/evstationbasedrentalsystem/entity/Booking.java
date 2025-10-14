package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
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

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_type")
    private BookingType bookingType;

    @Column(name = "is_active", nullable = false)
    private boolean is_active;

    @Column(name = "booking_time", nullable = false)
    private LocalDateTime bookingTime;

    public enum BookingStatus {
        PENDING, CONFIRMED, CANCELLED
    }

    public enum BookingType {
        PRE_BOOKED, ON_SPOT
    }

    // Default constructor for JPA
    public Booking() {
        this.bookingTime = LocalDateTime.now();
    }

    // Constructor with parameters
    public Booking(User user, Vehicle vehicle) {
        this();
        this.user = user;
        this.vehicle = vehicle;
        this.status = BookingStatus.PENDING;
        this.bookingType = BookingType.ON_SPOT;
        this.is_active = true;
    }
}
