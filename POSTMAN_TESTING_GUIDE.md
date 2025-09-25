{
  "status": "AVAILABLE",
  "page": 0,
  "size": 10
}# Hướng dẫn Test Vehicle Search API bằng Postman

## 🚀 Chuẩn bị

1. **Khởi động ứng dụng**: Đảm bảo Spring Boot đang chạy trên `http://localhost:8080`
2. **Mở Postman**: Download và cài đặt Postman nếu chưa có

## 📋 Danh sách API Endpoints để Test

### 1. **POST /api/vehicles/search** - Tìm kiếm nâng cao

**Cách setup trong Postman:**

1. **Method**: `POST`
2. **URL**: `http://localhost:8080/api/vehicles/search`
3. **Headers**: 
   - Key: `Content-Type`, Value: `application/json`
4. **Body** → **raw** → **JSON**:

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

**Các test case khác nhau:**

**Test 1: Tìm tất cả xe available**
```json
{
  "status": "AVAILABLE",
  "page": 0,
  "size": 5
}
```

**Test 2: Tìm xe theo loại**
```json
{
  "vehicleType": "bike",
  "page": 0,
  "size": 10
}
```

**Test 3: Tìm xe theo station**
```json
{
  "stationId": 1,
  "status": "AVAILABLE"
}
```

### 2. **GET /api/vehicles** - Lấy tất cả xe

**Cách setup:**
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/vehicles`
- **Headers**: Không cần

### 3. **GET /api/vehicles/{vehicleId}** - Lấy xe theo ID

**Cách setup:**
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/vehicles/1` (thay 1 bằng ID xe bạn muốn tìm)

### 4. **GET /api/vehicles/station/{stationId}** - Lấy xe theo trạm

**Cách setup:**
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/vehicles/station/1` (thay 1 bằng station ID)

### 5. **GET /api/vehicles/status/{status}** - Lấy xe theo trạng thái

**Các URL để test:**
- `http://localhost:8080/api/vehicles/status/AVAILABLE`
- `http://localhost:8080/api/vehicles/status/RESERVED`
- `http://localhost:8080/api/vehicles/status/RENTED`
- `http://localhost:8080/api/vehicles/status/MAINTENANCE`

### 6. **GET /api/vehicles/type/{vehicleType}** - Lấy xe theo loại

**Ví dụ:**
- `http://localhost:8080/api/vehicles/type/scooter`
- `http://localhost:8080/api/vehicles/type/bike`

### 7. **GET /api/vehicles/license-plate/{licensePlate}** - Tìm theo biển số

**Ví dụ:**
- `http://localhost:8080/api/vehicles/license-plate/29A-12345`

### 8. **GET /api/vehicles/low-battery** - Xe pin yếu

**Cách setup:**
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/vehicles/low-battery?threshold=25`
- **Params**: 
  - Key: `threshold`, Value: `25` (hoặc số % pin bạn muốn)

## 🔧 Cách tạo Collection trong Postman

### Bước 1: Tạo Collection mới
1. Click **"New"** → **"Collection"**
2. Đặt tên: **"EV Vehicle Search API"**
3. Mô tả: **"Test API tìm kiếm xe điện"**

### Bước 2: Thêm Environment (tùy chọn)
1. Click biểu tượng **Settings** (⚙️)
2. **"Manage Environments"** → **"Add"**
3. Tên: **"EV Local"**
4. Variable: `base_url`, Value: `http://localhost:8080`
5. Sau đó dùng `{{base_url}}/api/vehicles/search` thay vì URL đầy đủ

### Bước 3: Thêm từng request vào Collection

**Request 1: Advanced Search**
- Name: `Vehicle Advanced Search`
- Method: `POST`
- URL: `{{base_url}}/api/vehicles/search`
- Body: JSON như ở trên

**Request 2: Get All Vehicles**
- Name: `Get All Vehicles`
- Method: `GET`
- URL: `{{base_url}}/api/vehicles`

(Tiếp tục cho các endpoints khác...)

## 📊 Expected Responses

### Response thành công (200 OK):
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
  "number": 0,
  "first": true,
  "last": true
}
```

### Response không tìm thấy (404):
```json
{
  "timestamp": "2025-09-25T10:49:04.123",
  "status": 404,
  "error": "Not Found",
  "path": "/api/vehicles/999"
}
```

### Response lỗi validation (400):
```json
{
  "timestamp": "2025-09-25T10:49:04.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed"
}
```

## 🎯 Test Scenarios nên thử

### Scenario 1: Happy Path
1. Gọi GET `/api/vehicles` để xem danh sách
2. Chọn 1 xe, gọi GET `/api/vehicles/{id}` 
3. Tìm kiếm bằng POST `/api/vehicles/search` với filter

### Scenario 2: Edge Cases
1. Tìm kiếm với tất cả fields null
2. Tìm kiếm với ID không tồn tại
3. Tìm kiếm với page size = 0
4. Tìm kiếm với sortBy field không hợp lệ

### Scenario 3: Business Logic
1. Tìm xe AVAILABLE ở station cụ thể
2. Tìm xe pin thấp
3. Tìm xe theo partial license plate

## 🔍 Debugging Tips

1. **Check Console**: Xem logs trong terminal khi chạy Spring Boot
2. **Check Response Status**: 200 = OK, 404 = Not Found, 400 = Bad Request
3. **Check Response Time**: Nên < 1000ms cho search queries
4. **Validate JSON**: Đảm bảo request body đúng format JSON

## 📝 Sample Test Data

Nếu database trống, bạn có thể tạo test data bằng SQL:

```sql
INSERT INTO vehicles (station_id, vehicle_type, model, license_plate, battery_level, status, price_per_hour, is_active)
VALUES 
(1, 'scooter', 'Honda Wave', '29A-12345', 85, 'AVAILABLE', 12000.00, true),
(1, 'bike', 'Giant ATX', '29B-67890', 60, 'AVAILABLE', 8000.00, true),
(2, 'scooter', 'Yamaha Sirius', '30A-11111', 20, 'MAINTENANCE', 15000.00, true);
```

Bây giờ bạn có thể bắt đầu test với Postman! 🚀
