package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
    private Short id;

    @Column(name = "total_orders", nullable = false)
    private Long totalOrders;

    @Column(name = "total_penalty_cost", nullable = false)
    private BigDecimal totalPenaltyCost;

    @Column(name = "total_revenue", nullable = false)
    private BigDecimal totalRevenue;

    @Column(name = "total_customers", nullable = false)
    private Long totalCustomers;

    @Column(name = "total_rentals_in_progress", nullable = false)
    private Long totalRentalsInProgress;

    @Column(name = "total_vehicles", nullable = false)
    private Long totalVehicles;

    @Column(name = "last_updated", nullable = false)
    private OffsetDateTime lastUpdated;
}
