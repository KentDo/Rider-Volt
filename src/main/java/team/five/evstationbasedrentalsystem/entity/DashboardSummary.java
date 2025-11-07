package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "dashboard_summary")
public class DashboardSummary {

    @Id
    @NotNull(message = "ID cannot be null")
    @Positive(message = "ID must be positive")
    private Short id;

    @NotNull(message = "Total orders is required")
    @PositiveOrZero(message = "Total orders must be >= 0")
    @Column(name = "total_orders", nullable = false)
    private Long totalOrders;

    @NotNull(message = "Total penalty cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total penalty cost must be >= 0")
    @Digits(integer = 15, fraction = 2, message = "Total penalty cost format invalid (max 15 digits, 2 decimals)")
    @Column(name = "total_penalty_cost", nullable = false)
    private BigDecimal totalPenaltyCost;

    @NotNull(message = "Total revenue is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total revenue must be >= 0")
    @Digits(integer = 15, fraction = 2, message = "Total revenue format invalid (max 15 digits, 2 decimals)")
    @Column(name = "total_revenue", nullable = false)
    private BigDecimal totalRevenue;

    @NotNull(message = "Total customers is required")
    @PositiveOrZero(message = "Total customers must be >= 0")
    @Column(name = "total_customers", nullable = false)
    private Long totalCustomers;

    @NotNull(message = "Total rentals in progress is required")
    @PositiveOrZero(message = "Total rentals in progress must be >= 0")
    @Column(name = "total_rentals_in_progress", nullable = false)
    private Long totalRentalsInProgress;

    @NotNull(message = "Total vehicles is required")
    @PositiveOrZero(message = "Total vehicles must be >= 0")
    @Column(name = "total_vehicles", nullable = false)
    private Long totalVehicles;

    @NotNull(message = "Last updated time is required")
    @PastOrPresent(message = "Last updated time cannot be in the future")
    @Column(name = "last_updated", nullable = false)
    private OffsetDateTime lastUpdated;
}
