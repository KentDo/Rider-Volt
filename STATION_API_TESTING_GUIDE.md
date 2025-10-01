# Station API Testing Guide - GET Only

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

### 🏢 **Station Management APIs** (`/api/stations`)
All station endpoints return consistent JSON arrays with 200 status.
**🔓 Public Access**: No authentication required - accessible anywhere, anytime!

---

## 📋 All GET Endpoints - Simple & Clean

### 1. **GET /api/stations** - Get All Stations
**URL:** `http://localhost:8080/api/stations`  
**Method:** GET  
**Description:** Lấy tất cả stations trong hệ thống
**🔓 Public:** Không cần token

---

### 2. **GET /api/stations/{id}** - Get Station by ID
**URL:** `http://localhost:8080/api/stations/1`  
**Method:** GET  
**Description:** Lấy station theo ID (thay số 1 bằng ID cần tìm)
**Response:** Trả về 1 station object hoặc 404 nếu không tìm thấy
**🔓 Public:** Không cần token

**Test Cases:**
- `http://localhost:8080/api/stations/1` → EV Station Q1
- `http://localhost:8080/api/stations/2` → EV Station Q3
- `http://localhost:8080/api/stations/3` → EV Station Q7
- `http://localhost:8080/api/stations/999` → 404 Not Found

---

### 3. **GET /api/stations/status/{status}** - Get Stations by Status
**Available Status Values:**
- `http://localhost:8080/api/stations/status/ACTIVE`
- `http://localhost:8080/api/stations/status/INACTIVE`

**Method:** GET  
**Description:** Lấy stations theo trạng thái hoạt động
**🔓 Public:** Không cần token

**Test Cases:**
- `status=ACTIVE`: Trả về tất cả 3 stations (Q1, Q3, Q7)
- `status=INACTIVE`: Trả về [] (không có station inactive)
- `status=INVALID`: Trả về [] (status không hợp lệ)

---

## 💡 Response Logic - Đơn giản & Nhất quán

### ✅ **Khi tìm thấy data:**
**Trả về data - Status 200:**
- `GET /api/stations` → Array of all stations
- `GET /api/stations/1` → Single station object
- `GET /api/stations/status/ACTIVE` → Array of active stations

### ✅ **Khi KHÔNG tìm thấy:**
**Trả về empty array `[]` hoặc 404:**
- `GET /api/stations/999` → 404 Not Found (single station)
- `GET /api/stations/status/INACTIVE` → `[]` Status 200 (array)
- `GET /api/stations/status/INVALID` → `[]` Status 200 (array)

### 🎯 **Đặc điểm nhất quán:**
- **Array endpoints**: Luôn trả về Status 200 (có data hoặc `[]`)
- **Single object endpoints**: Trả về 200 (có data) hoặc 404 (không tìm thấy)

---

## 🎯 Sample Expected Response Format

### Array Response (GET /api/stations):
```json
[
  {
    "stationId": 1,
    "stationName": "EV Station Q1",
    "address": "123 Le Loi, District 1, HCMC",
    "latitude": 10.7769000,
    "longitude": 106.7009000,
    "status": "ACTIVE",
    "staffInChargeName": "Pham Thi D (Staff)",
    "staffInChargeId": 4,
    "isActive": true
  },
  {
    "stationId": 2,
    "stationName": "EV Station Q3",
    "address": "456 Cach Mang Thang 8, District 3, HCMC",
    "latitude": 10.7839000,
    "longitude": 106.6850000,
    "status": "ACTIVE",
    "staffInChargeName": "Hoang Van E (Staff)",
    "staffInChargeId": 5,
    "isActive": true
  },
  {
    "stationId": 3,
    "stationName": "EV Station Q7",
    "address": "789 Nguyen Van Linh, District 7, HCMC",
    "latitude": 10.7380000,
    "longitude": 106.7219000,
    "status": "ACTIVE",
    "staffInChargeName": "Pham Thi D (Staff)",
    "staffInChargeId": 4,
    "isActive": true
  }
]
```

### Single Object Response (GET /api/stations/1):
```json
{
  "stationId": 1,
  "stationName": "EV Station Q1",
  "address": "123 Le Loi, District 1, HCMC",
  "latitude": 10.7769000,
  "longitude": 106.7009000,
  "status": "ACTIVE",
  "staffInChargeName": "Pham Thi D (Staff)",
  "staffInChargeId": 4,
  "isActive": true
}
```

---

## 🏢 Database Sample Data Overview

**Current Stations in System:**
- **Station 1**: EV Station Q1 (District 1) - Staff: Pham Thi D
- **Station 2**: EV Station Q3 (District 3) - Staff: Hoang Van E  
- **Station 3**: EV Station Q7 (District 7) - Staff: Pham Thi D

**All stations currently have:**
- Status: `ACTIVE`
- isActive: `true`
- Proper coordinates (latitude/longitude)
- Assigned staff members

---

## 🔓 Public Access Features

### ✨ **No Authentication Required!**
- **Accessible anywhere**: Không cần VPN hay network đặc biệt
- **Accessible anytime**: Không bị giới hạn thời gian
- **No tokens needed**: Không cần login hay JWT token
- **Simple integration**: Dễ dàng tích hợp vào mobile apps, websites

### 🌐 **Perfect for:**
- **Public station finder apps**
- **Integration with maps** (Google Maps, etc.)
- **Third-party services**
- **Mobile applications**
- **Frontend development & testing**

---

## ✨ Perfect! 
**Station API đã sẵn sàng cho public access!** 🚀

## 🔥 **Current Features:**
- **Public Access**: Không cần authentication
- **Clean & Simple**: Chỉ 3 endpoints dễ nhớ
- **Realistic Data**: 3 stations thực tế tại HCMC
- **Consistent Response**: Logic response nhất quán
- **Swagger Integration**: Documentation tự động
