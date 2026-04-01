# 💧 Quản lý Dịch vụ Nước Sạch – Microservices
**Sinh viên:** Trần Mai Hương | **MSV:** B22DCCN424 | **Nhóm BTL:** 15

---
## 🚀 Khởi chạy (1 lệnh)
```bash
docker-compose up --build
```
Mở trình duyệt: **http://localhost:3000**

---
## 🔑 Tài khoản đăng nhập
| Username   | Password      | Vai trò    |
|------------|---------------|------------|
| admin      | admin123      | Admin      |
| quanly     | quanly123     | Quản lý    |
| nhanvien   | nhanvien123   | Nhân viên  |

---
## 🏗️ Kiến trúc – Flow mỗi Service
```
Client → Controller → Service → Repository → Database
```
| Service            | Port | DB               |
|--------------------|------|------------------|
| frontend (Nginx)   | 3000 | –                |
| api-gateway        | 8080 | –                |
| auth-service       | 8085 | db_auth          |
| khachhang-service  | 8081 | db_khachhang     |
| canho-service      | 8082 | db_canho         |
| hoadon-service     | 8083 | db_hoadon        |
| thongke-service    | 8084 | – (gọi 8081+8083)|

---
## 🛠️ Lệnh Docker hữu ích
```bash
docker-compose up --build       # Lần đầu
docker-compose up -d --build    # Chạy nền
docker-compose logs -f          # Xem log
docker-compose down             # Dừng, giữ data
docker-compose down -v          # Dừng + xóa data
```

---
## 🧪 Test API nhanh
```bash
# Đăng nhập
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Thêm khách hàng
curl -X POST http://localhost:8080/api/khach-hang \
  -H "Content-Type: application/json" \
  -d '{"hoTen":"Nguyen Van A","cccd":"012345678901","sdt":"0912345678"}'

# Lập hóa đơn
curl -X POST http://localhost:8080/api/hoa-don \
  -H "Content-Type: application/json" \
  -d '{"canHoId":1,"khachHangId":1,"thang":3,"nam":2026,"chiSoCu":1240,"chiSoMoi":1318,"loaiDichVu":"HO_GIA_DINH"}'

# Thống kê doanh thu
curl "http://localhost:8080/api/thong-ke/doanh-thu?tuThang=1&tuNam=2026&denThang=3&denNam=2026"
```

---
## 📐 Diagram trong Visual Paradigm
| Loại                 | Menu VP                | Mô tả                          |
|----------------------|------------------------|--------------------------------|
| Component Diagram    | UML > Component        | Kiến trúc tổng thể services    |
| Deployment Diagram   | UML > Deployment       | Docker containers & ports      |
| Sequence Diagram     | UML > Sequence         | Luồng gọi API giữa services    |
| Class Diagram        | UML > Class            | Entity trong từng service      |

## Cấu trúc thư mục
```nuocsach-microservices/
│
├── docker-compose.yml
├── README.md
│
├── frontend/                          ← Tách riêng hoàn toàn
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── index.html                     ← Trang đăng nhập
│   ├── css/style.css
│   ├── js/api.js
│   └── pages/
│       ├── dashboard.html
│       ├── khachhang.html
│       ├── canho.html
│       ├── hoadon.html
│       └── thongke.html
│
├── auth-service/                      ← Port 8085
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/nuocsach/auth/
│       │   ├── AuthServiceApplication.java
│       │   ├── controller/
│       │   │   └── AuthController.java
│       │   ├── service/
│       │   │   └── AuthService.java
│       │   ├── repository/
│       │   │   └── UserRepository.java
│       │   ├── entity/
│       │   │   └── User.java
│       │   ├── dto/
│       │   │   ├── LoginRequest.java
│       │   │   └── LoginResponse.java
│       │   └── security/
│       │       ├── JwtUtil.java
│       │       └── SecurityConfig.java
│       └── resources/
│           └── application.properties
│
├── khachhang-service/                 ← Port 8081
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/nuocsach/khachhang/
│       │   ├── KhachHangApplication.java
│       │   ├── controller/
│       │   │   └── KhachHangController.java   ← Nhận request
│       │   ├── service/
│       │   │   └── KhachHangService.java       ← Business logic
│       │   ├── repository/
│       │   │   └── KhachHangRepository.java    ← Truy vấn DB
│       │   ├── entity/
│       │   │   └── KhachHang.java
│       │   ├── dto/
│       │   │   ├── KhachHangRequest.java
│       │   │   └── ApiResponse.java
│       │   └── exception/
│       │       └── GlobalExceptionHandler.java
│       └── resources/
│           └── application.properties
│
├── canho-service/                     ← Port 8082
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       └── java/com/nuocsach/canho/
│           ├── CanHoApplication.java
│           ├── controller/CanHoController.java
│           ├── service/CanHoService.java
│           ├── repository/CanHoRepository.java
│           ├── entity/CanHo.java
│           └── dto/...
│
├── hoadon-service/                    ← Port 8083
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       └── java/com/nuocsach/hoadon/
│           ├── HoaDonApplication.java
│           ├── controller/HoaDonController.java
│           ├── service/HoaDonService.java
│           ├── repository/HoaDonRepository.java
│           ├── entity/HoaDon.java
│           └── dto/...
│
├── thongke-service/                   ← Port 8084
│   └── src/main/java/com/nuocsach/thongke/
│       ├── controller/ThongKeController.java
│       ├── service/ThongKeService.java
│       └── dto/...
│
└── api-gateway/                       ← Port 8080
    ├── Dockerfile
    ├── pom.xml
    └── src/main/resources/
        └── application.yml
```
