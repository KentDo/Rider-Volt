package team.five.evstationbasedrentalsystem.enums;

public enum BillingStatus {
    PENDING,    // Initial state when billing is created
    ACTIVE,     // Booking approved, billing is active
    COMPLETED,  // Payment received and processed
    CANCELLED   // Booking denied or cancelled
}