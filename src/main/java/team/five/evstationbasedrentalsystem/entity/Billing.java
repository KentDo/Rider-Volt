package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "billings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Billing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renter_id", nullable = false)
    @JsonIgnoreProperties("billings") // tránh recursion
    private Account renter;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "vehicle_id", nullable = false)
    @JsonIgnoreProperties("billings")
    private Vehicle vehicle;

    @NotNull
    @ColumnDefault("3")
    private Integer rentedDay;

    @NotNull
    @ColumnDefault("now()")
    private Instant bookingTime;

    private Double totalPrice;

    @NotNull
    @Column(name = "planned_start_date", nullable = false)
    private LocalDate plannedStartDate;

    @NotNull
    @Column(name = "planned_end_date", nullable = false)
    private LocalDate plannedEndDate;

    @Column(name = "actual_pickup_at")
    private Instant actualPickupAt;

    @Column(name = "actual_return_at")
    private Instant actualReturnAt;

    private String preImage;
    private String finalImage;

    @Column(name = "note")
    private String note;

    @NotNull
    @Enumerated(EnumType.STRING)
    @ColumnDefault("'WAITING'")
    private BillingStatus status;

    private Double penaltyCost;

    @Column(name = "start_day")
    private Instant startDay;

    @Column(name = "end_day")
    private Instant endDay;

}
