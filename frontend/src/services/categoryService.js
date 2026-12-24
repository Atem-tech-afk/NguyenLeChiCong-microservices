import { menuApi } from "./api";

// Service giao tiếp với menu-service (Port 8081) để quản lý Danh mục món
export const categoryService = {
  // Lấy toàn bộ danh mục
  getAll: async () => {
    const response = await menuApi.get("/categories");
    return response.data;
  },
  // Lấy chi tiết danh mục theo ID
  getById: async (id) => {
    const response = await menuApi.get(`/categories/${id}`);
    return response.data;
  },
  // Tạo danh mục mới
  create: async (data) => {
    const response = await menuApi.post("/categories", data);
    return response.data;
  },
  // Cập nhật danh mục theo ID
  update: async (id, data) => {
    const response = await menuApi.put(`/categories/${id}`, data);
    return response.data;
  },
  // Xóa danh mục theo ID
  remove: async (id) => {
    await menuApi.delete(`/categories/${id}`);
  },
};
