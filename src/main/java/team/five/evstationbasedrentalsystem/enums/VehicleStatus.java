package team.five.evstationbasedrentalsystem.enums;

public enum VehicleStatus {
    AVAILABLE,      // Vehicle is available for rent
    RENTED,         // Vehicle is currently rented
    MAINTENANCE,    // Vehicle is under maintenance
    RESERVED,       // Vehicle is not available for service
    LOCKED          // Vehicle is temporarily locked during payment process
}