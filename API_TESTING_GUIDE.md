# Vehicle API Testing Guide - GET Only

## 🚀 Quick Start
1. Khởi động Spring Boot: `mvn spring-boot:run` hoặc chạy từ IDE
2. Server chạy tại: `http://localhost:8080`
3. **🆕 Swagger UI**: `http://localhost:8080/swagger-ui.html` - Interactive API Documentation
4. **🆕 OpenAPI JSON**: `http://localhost:8080/v3/api-docs` - API specification

## 🎯 Swagger Documentation Features
- **Interactive Testing**: Test all endpoints directly from browser
- **Parameter Examples**: Pre-filled examples for easy testing
- **Response Schemas**: See exactly what data you'll get back
- **Request/Response Models**: Complete data structure documentation
- **Try It Out**: Execute real API calls with one click

---

## 📚 API Endpoints Categories

### 🔐 **Authentication APIs** (`/api`)
- `POST /api/register` - Register new user
- `POST /api/login` - User login  
- `POST /api/refresh` - Refresh access token
- `POST /api/logout` - User logout

### 🚗 **Vehicle Management APIs** (`/api/vehicles`)
All vehicle endpoints return consistent JSON arrays with 200 status.

---

## 📋 All GET Endpoints - Simple & Clean

### 1. **GET /api/vehicles** - Get All Vehicles
**URL:** `http://localhost:8080/api/vehicles`  
**Method:** GET  
**Description:** Lấy tất cả xe hoạt động

---

### 2. **GET /api/vehicles/{vehicleId}** - Get Vehicle by ID
**URL:** `http://localhost:8080/api/vehicles/1`  
**Method:** GET  
**Description:** Lấy xe theo ID (thay số 1 bằng ID cần tìm)
**Response:** Trả về array chứa 1 xe hoặc [] nếu không tìm thấy

---

### 3. **GET /api/vehicles/station/{stationId}** - Get Vehicles by Station
**Examples:**
- `http://localhost:8080/api/vehicles/station/1`
- `http://localhost:8080/api/vehicles/station/2`
- `http://localhost:8080/api/vehicles/station/3`

**Description:** Lấy xe available tại trạm cụ thể

### 3b. **GET /api/vehicles/station** - Get All Vehicles (no station filter)
**URL:** `http://localhost:8080/api/vehicles/station`  
**Description:** Trả về toàn bộ xe khi không chỉ định station

---

### 4. **GET /api/vehicles/status/{status}** - Get Vehicles by Status
**Available Status Values:**
- `http://localhost:8080/api/vehicles/status/AVAILABLE`
- `http://localhost:8080/api/vehicles/status/RESERVED`
- `http://localhost:8080/api/vehicles/status/RENTED`
- `http://localhost:8080/api/vehicles/status/MAINTENANCE`

### 4b. **GET /api/vehicles/status** - Get All Vehicles (no status filter)
**URL:** `http://localhost:8080/api/vehicles/status`  
**Description:** Trả về toàn bộ xe khi không chỉ định status

---

### 5. **GET /api/vehicles/type/{vehicleType}** - Get Vehicles by Type
**Examples:**
- `http://localhost:8080/api/vehicles/type/E-Scooter`
- `http://localhost:8080/api/vehicles/type/E-Bike`
- `http://localhost:8080/api/vehicles/type/E-Car`

### 5b. **GET /api/vehicles/type** - Get All Vehicles (no type filter)
**URL:** `http://localhost:8080/api/vehicles/type`  
**Description:** Trả về toàn bộ xe khi không chỉ định vehicle type

---

### 6. **GET /api/vehicles/low-battery** - Get Low Battery Vehicles
**URL:** `http://localhost:8080/api/vehicles/low-battery?threshold=80`  
**Method:** GET  
**Query Parameters:** 
- `threshold`: Mức pin tối thiểu (default: 20)

**Test Cases:**
- `threshold=80`: Trả về xe có pin < 80
- `threshold=70`: Trả về xe có pin < 70  
- `threshold=50`: Trả về xe có pin < 50
- `threshold=30`: Trả về một số xe (pin thấp)

---

### 7. **🆕 GET /api/vehicles/high-battery** - Get High Battery Vehicles
**URL:** `http://localhost:8080/api/vehicles/high-battery?threshold=70`  
**Method:** GET  
**Query Parameters:** 
- `threshold`: Mức pin tối thiểu (default: 80)

**Test Cases:**
- `threshold=70`: Trả về xe có pin >= 70
- `threshold=80`: Trả về xe có pin >= 80  
- `threshold=60`: Trả về xe có pin >= 60
- `threshold=95`: Trả về ít xe hoặc [] (pin rất cao)

**Description:** Trả về xe có mức pin cao hơn hoặc bằng ngưỡng

---

### 8. **🆕 GET /api/vehicles/max-price** - Get Vehicles by Max Price
**URL:** `http://localhost:8080/api/vehicles/max-price?maxPrice=50000`  
**Method:** GET  
**Query Parameters:** 
- `maxPrice`: Giá tối đa (bắt buộc)

**Test Cases:**
- `maxPrice=50000`: Trả về xe có giá <= 50,000 VNĐ/giờ
- `maxPrice=30000`: Trả về xe có giá <= 30,000 VNĐ/giờ  
- `maxPrice=25000`: Trả về xe có giá <= 25,000 VNĐ/giờ
- `maxPrice=300000`: Trả về nhiều xe (giá cao)
- `maxPrice=20000`: Trả về ít xe hoặc [] (giá thấp)

**Description:** Trả về xe có giá thấp hơn hoặc bằng mức giá tối đa

---

## 💡 Response Logic - Đơn giản & Nhất quán

### ✅ **Khi KHÔNG nhập parameter:**
**Trả về toàn bộ danh sách - Status 200:**
- `GET /api/vehicles/station` → Tất cả xe
- `GET /api/vehicles/status` → Tất cả xe  
- `GET /api/vehicles/type` → Tất cả xe

### ✅ **Khi nhập parameter KHÔNG match:**
**Trả về empty array `[]` - Status 200:**
- `GET /api/vehicles/999` → `[]` (ID không tồn tại)
- `GET /api/vehicles/station/999` → `[]`
- `GET /api/vehicles/status/INVALID` → `[]`
- `GET /api/vehicles/type/AIRPLANE` → `[]`
- `GET /api/vehicles/high-battery?threshold=100` → `[]` (không có xe pin 100%)
- `GET /api/vehicles/max-price?maxPrice=1000` → `[]` (không có xe giá dưới 1,000)

### 🎯 **Tất cả endpoints đều nhất quán:**
**Luôn trả về Status 200 với array (có data hoặc rỗng)**

---

## 🎯 Sample Expected Response Format

```json
[
  {
    "vehicleId": 1,
    "stationId": 1,
    "vehicleType": "E-Scooter",
    "model": "VinFast Evo200",
    "licensePlate": "59A1-123.45",
    "batteryLevel": 85,
    "status": "AVAILABLE",
    "pricePerHour": 30000.00,
    "isActive": true
  },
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
  }
]
```

---

## ✨ Perfect! 
**API đã sạch sẽ và thực tế với database!** 🚀

## 🔥 **Current Features:**
- **High Battery Search**: Tìm xe pin cao >= ngưỡng  
- **Max Price Search**: Tìm xe giá rẻ <= mức tối đa
- **Realistic Test Cases**: Phù hợp với dữ liệu thực tế
