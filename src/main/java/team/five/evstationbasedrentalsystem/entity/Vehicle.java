package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "vehicles")
@Getter @Setter
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "station_id")
    private Integer stationId;

    @Column(name = "vehicle_type", length = 50)
    private String vehicleType;

    @Column(name = "model", length = 50)
    private String model;

    @Column(name = "license_plate", length = 20)
    private String licensePlate;

    @Column(name = "battery_level")
    private Integer batteryLevel;

    @Column(name = "status", length = 20)
    private String status = "AVAILABLE";

    @Column(name = "price_per_hour", precision = 10, scale = 2)
    private BigDecimal pricePerHour;

    @Column(name = "is_active")
    private Boolean isActive = true;

    // Enum for status values
    public enum VehicleStatus {
        AVAILABLE,
        RESERVED,
        RENTED,
        MAINTENANCE
    }
}
