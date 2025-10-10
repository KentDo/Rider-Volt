package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "stations")
@Getter
@Setter
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "station_id")
    private Long stationId;

    @Column(name = "station_name", nullable = false, length = 100)
    private String stationName;

    @Column(name = "address", nullable = false, length = 200)
    private String address;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_in_charge", referencedColumnName = "user_id")
    private User staffInCharge;

    @Column(name = "is_active")
    private Boolean isActive = true;

    public enum StationStatus {
        ACTIVE, INACTIVE
    }

    // ✅ fix: thêm method này để StaffBookingService gọi getStation().getId()
    public Long getId() {
        return stationId;
    }
}
