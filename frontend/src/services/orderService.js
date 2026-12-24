import { orderApi } from "./api";

// Service giao tiếp với order-service (Port 8082) để quản lý Đơn hàng
export const orderService = {
  // Lấy toàn bộ đơn hàng
  getAll: async () => {
    const response = await orderApi.get("/orders");
    return response.data;
  },
  // Tìm kiếm theo mã đơn/tên/SĐT, lọc theo status và phân trang (page, size)
  search: async (params = {}) => {
    const response = await orderApi.get("/orders/search", { params });
    return response.data;
  },
  // Lấy chi tiết đơn hàng theo ID
  getById: async (id) => {
    const response = await orderApi.get(`/orders/${id}`);
    return response.data;
  },
  // Tạo đơn hàng mới (order-service kiểm tra giá bên menu-service và bắn event RabbitMQ)
  create: async (data) => {
    const response = await orderApi.post("/orders", data);
    return response.data;
  },
  // Cập nhật trạng thái đơn hàng (PENDING, BREWING_QUEUED, PREPARING, COMPLETED, PAID, CANCELLED)
  updateStatus: async (id, status) => {
    const response = await orderApi.patch(`/orders/${id}/status`, { status });
    return response.data;
  },
  // Xóa đơn hàng theo ID
  remove: async (id) => {
    await orderApi.delete(`/orders/${id}`);
  },
};
