# BOOKING API TEST FORMAT

## 🔐 Login trước (để lấy token):
```
POST /api/login
{
  "email": "",
  "password": ""
}
```

## 📋 Booking Request:
```
POST /api/booking
Authorization: Bearer <token>

{
  "userId": 1,
  "vehicleId": 2,
  "startTime": "2025-01-16T10:00:00",
  "endTime": "2025-01-16T20:00:00"
}
```

## ✅ Success Response:
```json
{
  "bookingId": 1,
  "userId": 1,
  "userName": "",
  "vehicleId": 2,
  "vehicleModel": "",
  "vehicleLicensePlate": "",
  "startTime": "2025-01-16T10:00:00",
  "endTime": "2025-01-16T20:00:00",
  "status": "PENDING",
  "bookingType": "ON_SPOT",
  "isActive": true,
  "bookingTime": "",
  "message": "Booking created successfully",
  "success": true
}
```

## ❌ NEW Business Rules Validation Errors:
```json
{
  "timestamp": "2025-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    "Booking duration must be at least 8 hours",
    "Cannot book more than 2 weeks in advance",
    "Vehicle is already booked during the requested time period (including 1-day buffer for maintenance)",
    "Vehicle is not available for booking"
  ]
}
```

## 📝 Business Rules Summary:
- ⏰ Minimum 8 hours duration
- 📅 Maximum 2 weeks advance booking
- 🚗 Vehicle must be AVAILABLE and active
- 🛠️ 1-day buffer before/after existing bookings for maintenance
- ✅ Short-term rentals allowed if they end 1+ day before existing bookings
