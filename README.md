# Hệ Thống Quản Lý Quán Cà Phê (Microservices)

- **Sinh viên thực hiện:** Nguyễn Lê Chí Công
- **MSSV:** `2124110094`
- **Lớp:** `CCQ2411C`
- **Đề tài:** Quản lý quán cà phê (Spring Boot Microservices + ReactJS)

---

## 1. Kiến trúc 7 Microservices

| STT | Service | Port | Database | Hệ quản trị CSDL |
| :-: | :--- | :---: | :--- | :--- |
| 1 | `menu-service` | `8081` | `menu_db` | MySQL |
| 2 | `order-service` | `8082` | `order_db` | SQL Server |
| 3 | `customer-service` | `8083` | `customer_db` | MySQL |
| 4 | `inventory-service` | `8084` | `inventory_db` | MySQL |
| 5 | `preparation-service` | `8085` | `preparation_db` | SQL Server |
| 6 | `payment-service` | `8086` | `payment_db` | SQL Server |
| 7 | `employee-service` | `8087` | `employee_db` | MySQL |

- **Frontend:** `frontend/` (chạy tại `http://localhost:5173`)

---

## 2. Công nghệ sử dụng

- **Backend:** Java 25, Spring Boot, Spring Data JPA, Spring Validation
- **Giao tiếp liên service:**
  - Đồng bộ: `RestClient`
  - Bất đồng bộ: `RabbitMQ` (Spring AMQP, `JacksonJsonMessageConverter`)
- **Cơ sở dữ liệu:** MySQL (cổng `3306`) & Microsoft SQL Server (cổng `1434`)
- **Frontend:** ReactJS, Vite, Axios

---

## 3. Các chức năng & Quy trình nghiệp vụ đã hoàn thành

### Quy trình liên service kết hợp `RestClient` + `RabbitMQ`
1. **Tạo đơn hàng (`POST /api/orders`):**
   - `order-service` gọi **RestClient** sang `menu-service` để xác thực sản phẩm và lấy đơn giá thực tế.
   - Lưu đơn hàng (`PENDING`) và đẩy message bất đồng bộ qua **RabbitMQ** (`order.inventory.exchange` → `order.inventory.queue`) sang `inventory-service` để tự động trừ tồn kho (có kiểm tra idempotency theo `orderId`).
2. **Hủy đơn hàng (`POST /api/orders/{id}/cancel`):**
   - `order-service` gọi **RestClient** sang `payment-service` kiểm tra đơn chưa thanh toán thành công (`SUCCESS`) và gọi **RestClient** sang `preparation-service` hủy phiếu pha chế (nếu có và chưa hoàn tất).
   - Cập nhật trạng thái đơn thành `CANCELLED` và đẩy message qua **RabbitMQ** (`order.inventory.exchange` → `order.inventory.restore.queue`) sang `inventory-service` để hoàn lại tồn kho (`RESTORE`, có kiểm tra idempotency).

### Quy trình nghiệp vụ đồng bộ (`RestClient`) & CRUD
3. **Gửi pha chế (`POST /api/orders/{id}/send-to-preparation`):** `order-service` gọi `preparation-service` tạo phiếu pha chế (`WAITING`) và chuyển trạng thái đơn sang `BREWING_QUEUED`.
4. **Thanh toán (`POST /api/orders/{id}/pay`):** `order-service` gọi `payment-service` ghi nhận giao dịch thanh toán và chuyển trạng thái đơn sang `PAID`.
5. **Tác vụ định kỳ & Cảnh báo (`@Scheduled` + `RabbitMQ`):** `inventory-service` (`LowStockAlertScheduler`) định kỳ quét các nguyên liệu dưới ngưỡng cảnh báo và gửi thông báo qua RabbitMQ (`inventory.lowstock.queue`).
6. **Quản lý CRUD, tìm kiếm, phân trang & validation** cho toàn bộ 7 service (Danh mục, Món uống, Đơn hàng, Khách hàng, Kho nguyên liệu, Pha chế, Thanh toán & Chốt ca, Nhân viên & Ca làm việc) cùng giao diện Client & Admin bằng ReactJS.

---

## 4. Hướng dẫn khởi chạy

1. **Khởi tạo Database:**
   - MySQL: chạy script [database/seed_mysql.sql](database/seed_mysql.sql)
   - SQL Server: chạy script [database/seed_sqlserver.sql](database/seed_sqlserver.sql)
2. **Khởi động RabbitMQ:** chạy trên `localhost:5672` (`guest` / `guest`).
3. **Khởi động các Backend services:** chạy `.\mvnw.cmd spring-boot:run` trong từng thư mục `backend/*-service`.
4. **Khởi động Frontend:**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
