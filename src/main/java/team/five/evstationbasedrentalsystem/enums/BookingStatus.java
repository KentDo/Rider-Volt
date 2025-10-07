package team.five.evstationbasedrentalsystem.enums;

public enum BookingStatus {
    PENDING,    // Initial state when booking is created
    APPROVED,   // Staff has approved the booking
    DENIED,     // Staff has denied the booking
    COMPLETED,  // Rental completed and vehicle returned
    CANCELLED   // User cancelled the booking
}