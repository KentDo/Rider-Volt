package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "billings")
public class Billing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renter_id", nullable = false)
    private Account renter;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @NotNull
    @ColumnDefault("3")
    @Column(name = "rented_day", nullable = false)
    private Integer rentedDay;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "booking_time", nullable = false)
    private Instant bookingTime;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @NotNull
    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @ColumnDefault("''")
    @Column(name = "pre_image", length = Integer.MAX_VALUE)
    private String preImage;

    @ColumnDefault("''")
    @Column(name = "final_image", length = Integer.MAX_VALUE)
    private String finalImage;

    @NotNull
    @Enumerated(EnumType.STRING)
    @ColumnDefault("'PENDING'")
    @Column(name = "status", nullable = false)
    private BillingStatus status;
}