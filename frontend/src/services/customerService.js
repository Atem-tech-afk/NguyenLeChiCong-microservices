import { customerApi } from "./api";

// Service giao tiếp với customer-service (Port 8083) để quản lý Khách hàng & Tích điểm
export const customerService = {
  // Lấy toàn bộ khách hàng
  getAll: async () => {
    const response = await customerApi.get("/customers");
    return response.data;
  },
  // Tìm kiếm theo từ khóa (tên/SĐT/email), lọc theo hạng (tier) và phân trang
  search: async (params = {}) => {
    const response = await customerApi.get("/customers/search", { params });
    return response.data;
  },
  // Lấy thông tin khách hàng theo ID
  getById: async (id) => {
    const response = await customerApi.get(`/customers/${id}`);
    return response.data;
  },
  // Tra cứu khách hàng theo số điện thoại
  getByPhone: async (phone) => {
    const response = await customerApi.get(`/customers/phone/${phone}`);
    return response.data;
  },
  // Tạo khách hàng mới
  create: async (data) => {
    const response = await customerApi.post("/customers", data);
    return response.data;
  },
  // Cập nhật thông tin khách hàng
  update: async (id, data) => {
    const response = await customerApi.put(`/customers/${id}`, data);
    return response.data;
  },
  // Cộng điểm tích lũy cho khách hàng
  addPoints: async (id, points) => {
    const response = await customerApi.post(`/customers/${id}/points`, { points });
    return response.data;
  },
  // Xóa khách hàng theo ID
  remove: async (id) => {
    await customerApi.delete(`/customers/${id}`);
  },
};
