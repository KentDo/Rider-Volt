# Vehicle Search API Documentation

## Overview
The Vehicle Search functionality has been successfully implemented with the following components:

### 1. Database Entity Mapping
- Created `Vehicle.java` entity that maps to your `vehicles` table
- Includes all fields: vehicle_id, station_id, vehicle_type, model, license_plate, battery_level, status, price_per_hour, is_active
- Supports the status enum values: AVAILABLE, RESERVED, RENTED, MAINTENANCE

### 2. Available API Endpoints

#### **POST /api/vehicles/search** - Advanced Search with Filters
Search vehicles with multiple criteria and pagination.

**Request Body Example:**
```json
{
  "vehicleType": "scooter",
  "model": "honda",
  "licensePlate": "29A",
  "status": "AVAILABLE",
  "stationId": 1,
  "minBatteryLevel": 50,
  "maxPricePerHour": 15000,
  "page": 0,
  "size": 10,
  "sortBy": "pricePerHour",
  "sortDirection": "ASC"
}
```

**Response:**
```json
{
  "content": [
    {
      "vehicleId": 1,
      "stationId": 1,
      "vehicleType": "scooter",
      "model": "honda wave",
      "licensePlate": "29A-12345",
      "batteryLevel": 85,
      "status": "AVAILABLE",
      "pricePerHour": 12000.00,
      "isActive": true
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

#### **GET /api/vehicles** - Get All Active Vehicles
Returns all active vehicles in the system.

#### **GET /api/vehicles/{vehicleId}** - Get Vehicle by ID
Get specific vehicle details by vehicle ID.

#### **GET /api/vehicles/station/{stationId}** - Get Available Vehicles by Station
Get all available vehicles at a specific station.

#### **GET /api/vehicles/status/{status}** - Get Vehicles by Status
Get all vehicles with a specific status (AVAILABLE, RESERVED, RENTED, MAINTENANCE).

#### **GET /api/vehicles/type/{vehicleType}** - Get Vehicles by Type
Get all vehicles of a specific type (e.g., "scooter", "bike").

#### **GET /api/vehicles/license-plate/{licensePlate}** - Get Vehicle by License Plate
Find a specific vehicle by its license plate.

#### **GET /api/vehicles/low-battery?threshold=20** - Get Low Battery Vehicles
Get vehicles with battery level below the specified threshold (default: 20%).

### 3. Search Features
- **Text Search**: Partial matching for vehicle type, model, and license plate
- **Exact Filtering**: Station ID, status, battery level, price range
- **Pagination**: Page size, page number, sorting by any field
- **Only Active Vehicles**: Automatically filters out inactive vehicles

### 4. Security Configuration
- Vehicle endpoints are publicly accessible (no authentication required)
- All other endpoints still require JWT authentication

### 5. Usage Examples

**Search for available scooters at station 1:**
```bash
curl -X POST http://localhost:8080/api/vehicles/search \
  -H "Content-Type: application/json" \
  -d '{"vehicleType": "scooter", "status": "AVAILABLE", "stationId": 1}'
```

**Get all available vehicles at station 5:**
```bash
curl http://localhost:8080/api/vehicles/station/5
```

**Find vehicles with low battery:**
```bash
curl http://localhost:8080/api/vehicles/low-battery?threshold=25
```

## Implementation Details

### Files Created:
1. `Vehicle.java` - JPA Entity
2. `VehicleRepository.java` - Data access layer with custom queries
3. `VehicleSearchRequest.java` - DTO for search parameters
4. `VehicleResponse.java` - DTO for API responses
5. `VehicleService.java` - Business logic layer
6. `VehicleController.java` - REST API endpoints

### Files Modified:
1. `SecurityConfig.java` - Added public access for vehicle endpoints

The system is now ready to handle vehicle searches without requiring user authentication, as requested!
