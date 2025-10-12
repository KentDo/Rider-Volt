package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "rental_contracts")
public class RentalContract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long contractId;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "staff_id")
    private User staff; // nhân viên hỗ trợ

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double totalCost;

    @Enumerated(EnumType.STRING)
    private ContractStatus status = ContractStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String conditionNotes;

    @Column(columnDefinition = "TEXT")
    private String conditionPhotos; // JSON string of photo URLs/paths

    private LocalDateTime conditionConfirmedAt;

    private boolean signedOnPaper = false;

    private LocalDateTime signedAt;
    public enum ContractStatus {
        PENDING, SIGNED, ACTIVE, COMPLETED, CANCELLED
    }

}
