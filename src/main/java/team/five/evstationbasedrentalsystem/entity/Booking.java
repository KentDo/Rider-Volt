package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.*;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;
import team.five.evstationbasedrentalsystem.enums.BookingType;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@EqualsAndHashCode(exclude = {"user", "vehicle", "station", "billing", "approvedBy"})
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "station_id")
    private Station station;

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

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Billing billing;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private Staff approvedBy;

    @Column(name = "approval_time")
    private LocalDateTime approvalTime;

    @Column(name = "note")
    private String note;

    @Column(name = "photo_url")
    private String photoUrl;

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
