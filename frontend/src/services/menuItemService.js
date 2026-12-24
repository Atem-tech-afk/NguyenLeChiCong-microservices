import { menuApi } from "./api";

// Service giao tiếp với menu-service (Port 8081) để quản lý Thực đơn & Upload ảnh
export const menuItemService = {
  // Lấy toàn bộ món ăn (dùng cho trang Client MenuPage)
  getAll: async () => {
    const response = await menuApi.get("/menu-items");
    return response.data;
  },
  // Tìm kiếm, lọc (keyword, categoryId, available) và phân trang (page, size)
  search: async (params = {}) => {
    const response = await menuApi.get("/menu-items/search", { params });
    return response.data;
  },
  // Lấy chi tiết một món theo ID
  getById: async (id) => {
    const response = await menuApi.get(`/menu-items/${id}`);
    return response.data;
  },
  // Lọc danh sách món theo ID danh mục
  getByCategory: async (categoryId) => {
    const response = await menuApi.get(`/menu-items/category/${categoryId}`);
    return response.data;
  },
  // Thêm món mới
  create: async (data) => {
    const response = await menuApi.post("/menu-items", data);
    return response.data;
  },
  // Cập nhật thông tin món theo ID
  update: async (id, data) => {
    const response = await menuApi.put(`/menu-items/${id}`, data);
    return response.data;
  },
  // Xóa món theo ID
  remove: async (id) => {
    await menuApi.delete(`/menu-items/${id}`);
  },
  // Upload file ảnh lên menu-service và nhận lại URL ảnh
  uploadImage: async (file) => {
    const formData = new FormData();
    formData.append("file", file);
    const response = await menuApi.post("/uploads/image", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    return response.data;
  },
};
