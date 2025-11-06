package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(
        name = "vehicles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_vehicle_code", columnNames = "code")
        }
)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã hoặc biển số xe (duy nhất trong hệ thống) */
    @NotBlank(message = "Vehicle code cannot be blank")
    @Size(min = 3, max = 50, message = "Vehicle code must be between 3 and 50 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9\\-]+$",
            message = "Vehicle code must contain only letters, numbers, or dashes"
    )
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /** Model của xe */
    @NotNull(message = "Model is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "model_id", nullable = false)
    @JsonIgnoreProperties({"vehicles"})
    private Model model;

    /** Trạm hiện tại của xe */
    @NotNull(message = "Station is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "station_id", nullable = false)
    @JsonIgnoreProperties({"vehicles", "staff"})
    private Station station;

    /** Danh sách các billing liên quan đến xe */
    @OneToMany(mappedBy = "vehicle")
    @JsonIgnoreProperties({"vehicle", "renter"})
    private Set<Billing> billings = new LinkedHashSet<>();

    /** Trạng thái xe (AVAILABLE, RENTED, MAINTENANCE, v.v.) */
    @NotNull(message = "Vehicle status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "vehicles_status")
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    /** Mức pin hiện tại (0–100%) */
    @NotNull(message = "Current battery level is required")
    @Min(value = 0, message = "Current battery level cannot be negative")
    @Max(value = 100, message = "Current battery level cannot exceed 100%")
    @Column(name = "current_pin", nullable = false)
    private Short currentPin = 100; // Mặc định pin đầy
}
