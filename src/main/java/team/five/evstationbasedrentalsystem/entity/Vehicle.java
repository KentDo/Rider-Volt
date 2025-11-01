package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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
@Table(name = "vehicles")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "model_id", nullable = false)
    @JsonIgnoreProperties({"vehicles"})
    private Model model;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "station_id", nullable = false)
    @JsonIgnoreProperties({"vehicles", "staff"})
    private Station station;

    @OneToMany(mappedBy = "vehicle")
    @JsonIgnoreProperties({"vehicle", "renter"})
    private Set<Billing> billings = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "vehicles_status")
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    // ✅ Thêm thuộc tính pin hiện tại
    @NotNull
    @Column(name = "current_pin")
    private Short currentPin = 100; // Mặc định pin đầy
}
