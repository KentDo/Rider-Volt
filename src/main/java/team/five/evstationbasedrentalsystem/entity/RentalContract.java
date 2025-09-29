package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;

import java.time.LocalDateTime;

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

    private String signedDocUrl;
    public enum ContractStatus {
        PENDING, SIGNED, ACTIVE, COMPLETED, CANCELLED
    }

    public RentalContract() {
    }

    public RentalContract(Long contractId, Booking booking, User user, Vehicle vehicle, User staff, LocalDateTime startTime, LocalDateTime endTime, Double totalCost, ContractStatus status, String signedDocUrl) {
        this.contractId = contractId;
        this.booking = booking;
        this.user = user;
        this.vehicle = vehicle;
        this.staff = staff;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalCost = totalCost;
        this.status = status;
        this.signedDocUrl = signedDocUrl;
    }

    public RentalContract(Long contractId, User user, Vehicle vehicle, User staff, LocalDateTime startTime, LocalDateTime endTime, Double totalCost, ContractStatus status, String signedDocUrl) {
        this.contractId = contractId;
        this.user = user;
        this.vehicle = vehicle;
        this.staff = staff;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalCost = totalCost;
        this.status = status;
        this.signedDocUrl = signedDocUrl;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public User getStaff() {
        return staff;
    }

    public void setStaff(User staff) {
        this.staff = staff;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
    }

    public String getSignedDocUrl() {
        return signedDocUrl;
    }

    public void setSignedDocUrl(String signedDocUrl) {
        this.signedDocUrl = signedDocUrl;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }


}
