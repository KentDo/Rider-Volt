package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private static Long vehicleId;

    @ManyToOne
    @JoinColumn(name = "station_id")
    private Station station; // ✅ thay Integer bằng quan hệ ManyToOne để StaffBookingService dùng được

    @Column(name = "vehicle_type", length = 50)
    private String vehicleType;

    @Column(name = "model", length = 50)
    private String model;

    @Column(name = "license_plate", length = 20)
    private String licensePlate;

    @Column(name = "battery_level")
    private Integer batteryLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private VehicleStatus status = VehicleStatus.AVAILABLE; // ✅ dùng enum thay vì String

    @Column(name = "price_per_hour", precision = 10, scale = 2)
    private BigDecimal pricePerHour;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings;

    public void addBooking(Booking booking) {
        this.bookings.add(booking);
        booking.setVehicle(this);
    }

    public void removeBooking(Booking booking) {
        this.bookings.remove(booking);
        booking.setVehicle(null);
    }



    // Enum for status values
    public enum VehicleStatus {
        AVAILABLE,
        RESERVED,
        RENTED,
        MAINTENANCE
    }
    // ✅ thêm getter tương thích với service
    public Long getVehicleId() {
        return vehicleId;
    }
}
