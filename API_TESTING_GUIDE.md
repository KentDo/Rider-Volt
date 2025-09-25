# Vehicle API Testing Guide - Complete Reference

## 🚀 Quick Start
1. Khởi động Spring Boot: `mvn spring-boot:run` hoặc chạy từ IDE
2. Server chạy tại: `http://localhost:8080`
3. Mở Postman và test các endpoints dưới đây

## 📋 Complete API Endpoints

### 1. **POST /api/vehicles/search** - Advanced Search
**URL:** `http://localhost:8080/api/vehicles/search`  
**Method:** POST  
**Headers:** `Content-Type: application/json`

**Test Case 1: Tìm tất cả xe available**
```json
{
  "status": "AVAILABLE",
  "page": 0,
  "size": 10
}
```

**Test Case 2: Tìm xe theo loại**
```json
{
  "vehicleType": "E-Scooter",
  "status": "AVAILABLE",
  "page": 0,
  "size": 5
}
```

**Test Case 3: Tìm xe theo trạm**
```json
{
  "stationId": 1,
  "status": "AVAILABLE",
  "page": 0,
  "size": 10
}
```

**Test Case 4: Tìm xe với mức pin tối thiểu**
```json
{
  "minBatteryLevel": 80,
  "status": "AVAILABLE",
  "sortBy": "batteryLevel",
  "sortDirection": "DESC"
}
```

**Test Case 5: Tìm xe theo khoảng giá**
```json
{
  "maxPricePerHour": 150000,
  "status": "AVAILABLE",
  "sortBy": "pricePerHour",
  "sortDirection": "ASC"
}
```

**Test Case 6: Tìm xe theo model**
```json
{
  "model": "VinFast Evo200",
  "status": "AVAILABLE"
}
```

**Test Case 7: Tìm xe theo biển số (partial)**
```json
{
  "licensePlate": "51H-999.88",
  "page": 0,
  "size": 10
}
```

**Test Case 8: Full search với tất cả filter**
```json
{
  "vehicleType": "E-Scooter",
  "model": "VinFast Evo200",
  "licensePlate": "59A1-123.45",
  "status": "AVAILABLE",
  "stationId": 1,
  "minBatteryLevel": 50,
  "maxPricePerHour": 150000,
  "page": 0,
  "size": 10,
  "sortBy": "pricePerHour",
  "sortDirection": "ASC"
}
```

### 2. **GET /api/vehicles** - Get All Vehicles
**URL:** `http://localhost:8080/api/vehicles`  
**Method:** GET  
**Headers:** Không cần

### 3. **GET /api/vehicles/{vehicleId}** - Get Vehicle by ID
**URL:** `http://localhost:8080/api/vehicles/1`  
**Method:** GET  
**Note:** Thay số 1 bằng ID xe bạn muốn tìm

### 4. **GET /api/vehicles/station/{stationId}** - Get Vehicles by Station
**URL:** `http://localhost:8080/api/vehicles/station/1`  
**Method:** GET  
**Note:** Thay số 1 bằng station ID

### 4b. **GET /api/vehicles/station** - Get All Vehicles (no station filter)
**URL:** `http://localhost:8080/api/vehicles/station`  
**Method:** GET  
**Note:** Trả về toàn bộ xe khi không chỉ định station ID

### 5. **GET /api/vehicles/status/{status}** - Get Vehicles by Status
**Available Status Values:**
- `http://localhost:8080/api/vehicles/status/AVAILABLE`
- `http://localhost:8080/api/vehicles/status/RESERVED`
- `http://localhost:8080/api/vehicles/status/RENTED`
- `http://localhost:8080/api/vehicles/status/MAINTENANCE`

### 5b. **GET /api/vehicles/status** - Get All Vehicles (no status filter)
**URL:** `http://localhost:8080/api/vehicles/status`  
**Method:** GET  
**Note:** Trả về toàn bộ xe khi không chỉ định status

### 6. **GET /api/vehicles/type/{vehicleType}** - Get Vehicles by Type
**Examples:**
- `http://localhost:8080/api/vehicles/type/E-Scooter`
- `http://localhost:8080/api/vehicles/type/E-Bike`
- `http://localhost:8080/api/vehicles/type/E-Car`

### 6b. **GET /api/vehicles/type** - Get All Vehicles (no type filter)
**URL:** `http://localhost:8080/api/vehicles/type`  
**Method:** GET  
**Note:** Trả về toàn bộ xe khi không chỉ định vehicle type

### 7. **GET /api/vehicles/license-plate/{licensePlate}** - Find by License Plate
**URL:** `http://localhost:8080/api/vehicles/license-plate/59A1-123.45`  
**Method:** GET  
**Note:** Thay bằng biển số xe bạn muốn tìm

### 8. **GET /api/vehicles/low-battery** - Get Low Battery Vehicles
**URL:** `http://localhost:8080/api/vehicles/low-battery?threshold=80`  
**Method:** GET  
**Query Parameters:** 
- `threshold`: Mức pin tối thiểu (default: 20)

**Expected Response với threshold=80:**
Sẽ trả về những xe có batteryLevel < 80:
```json
[
  {
    "vehicleId": 2,
    "stationId": 1,
    "vehicleType": "E-Bike",
    "model": "YADEA G5",
    "licensePlate": "59B2-678.90",
    "batteryLevel": 60,
    "status": "AVAILABLE",
    "pricePerHour": 25000.00,
    "isActive": true
  },
  {
    "vehicleId": 4,
    "stationId": 2,
    "vehicleType": "E-Scooter",
    "model": "Honda EM1 e:",
    "licensePlate": "59C1-555.66",
    "batteryLevel": 40,
    "status": "MAINTENANCE",
    "pricePerHour": 28000.00,
    "isActive": true
  },
  {
    "vehicleId": 5,
    "stationId": 2,
    "vehicleType": "E-Car",
    "model": "Tesla Model 3",
    "licensePlate": "51K-111.22",
    "batteryLevel": 75,
    "status": "AVAILABLE",
    "pricePerHour": 200000.00,
    "isActive": true
  },
  {
    "vehicleId": 6,
    "stationId": 3,
    "vehicleType": "E-Scooter",
    "model": "Gogoro VIVA",
    "licensePlate": "59D1-888.88",
    "batteryLevel": 50,
    "status": "RESERVED",
    "pricePerHour": 32000.00,
    "isActive": true
  },
  {
    "vehicleId": 8,
    "stationId": 2,
    "vehicleType": "E-Bike",
    "model": "Dat Bike Weaver 200",
    "licensePlate": "59E2-222.99",
    "batteryLevel": 65,
    "status": "AVAILABLE",
    "pricePerHour": 27000.00,
    "isActive": true
  }
]
```

**KHÔNG nên trả về:**
- Vehicle ID 1 (batteryLevel = 85, >= 80)

**Test Cases khác:**
- `threshold=70`: Chỉ trả về xe có pin < 70 (ID: 2,4,6,8)
- `threshold=50`: Chỉ trả về xe có pin < 50 (ID: 4)
- `threshold=90`: Trả về tất cả xe (tất cả đều < 90)

## 💡 Updated Logic - Response Behavior

### ✅ **Khi KHÔNG nhập parameter (gọi endpoint base):**
**Trả về toàn bộ danh sách - Status 200:**
- `GET /api/vehicles/station` → Trả về tất cả xe (như `/api/vehicles`)
- `GET /api/vehicles/status` → Trả về tất cả xe (như `/api/vehicles`)  
- `GET /api/vehicles/type` → Trả về tất cả xe (như `/api/vehicles`)

### ✅ **Khi nhập parameter hợp lệ NHƯNG không match:**
**Trả về empty array `[]` - Status 200:**
- `GET /api/vehicles/station/999` → `[]` (station không tồn tại)
- `GET /api/vehicles/status/INVALID` → `[]` (status không hợp lệ)
- `GET /api/vehicles/type/BICYCLE` → `[]` (type không có trong DB)

### ❌ **Chỉ single object endpoints mới trả về 404:**
- `GET /api/vehicles/999` → 404 (vehicle ID không tồn tại)
- `GET /api/vehicles/license-plate/NOTEXIST` → 404 (biển số không tồn tại)

## 🎯 New Test Examples

### Test "không nhập parameter":
1. `GET http://localhost:8080/api/vehicles/station` → Tất cả xe
2. `GET http://localhost:8080/api/vehicles/status` → Tất cả xe  
3. `GET http://localhost:8080/api/vehicles/type` → Tất cả xe

### Test "nhập nhưng không match":
1. `GET http://localhost:8080/api/vehicles/station/999` → `[]`
2. `GET http://localhost:8080/api/vehicles/status/BROKEN` → `[]`
3. `GET http://localhost:8080/api/vehicles/type/AIRPLANE` → `[]`

**Perfect!** Giờ logic đã rõ ràng và user-friendly hơn! 🚀
