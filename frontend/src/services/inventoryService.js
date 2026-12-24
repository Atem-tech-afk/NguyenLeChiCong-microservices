import { inventoryApi } from "./api";

// Service giao tiếp với inventory-service (Port 8084) để quản lý Kho nguyên liệu
export const inventoryService = {
  // Lấy toàn bộ danh sách nguyên liệu
  getAllIngredients: async () => {
    const response = await inventoryApi.get("/inventory/ingredients");
    return response.data;
  },
  // Tìm kiếm nguyên liệu theo keyword, lọc sắp hết hàng (lowStock) và phân trang
  searchIngredients: async (params = {}) => {
    const response = await inventoryApi.get("/inventory/ingredients/search", { params });
    return response.data;
  },
  // Lấy danh sách nguyên liệu đang dưới ngưỡng cảnh báo tồn kho
  getLowStock: async () => {
    const response = await inventoryApi.get("/inventory/ingredients/low-stock");
    return response.data;
  },
  // Thêm nguyên liệu mới
  createIngredient: async (data) => {
    const response = await inventoryApi.post("/inventory/ingredients", data);
    return response.data;
  },
  // Cập nhật thông tin nguyên liệu
  updateIngredient: async (id, data) => {
    const response = await inventoryApi.put(`/inventory/ingredients/${id}`, data);
    return response.data;
  },
  // Xóa nguyên liệu theo ID
  removeIngredient: async (id) => {
    await inventoryApi.delete(`/inventory/ingredients/${id}`);
  },
  // Nhập kho thêm số lượng cho nguyên liệu
  importStock: async (payload) => {
    const response = await inventoryApi.post("/inventory/import", payload);
    return response.data;
  },
  // Xuất kho trừ số lượng nguyên liệu
  exportStock: async (payload) => {
    const response = await inventoryApi.post("/inventory/export", payload);
    return response.data;
  },
  // Lấy lịch sử toàn bộ giao dịch nhập/xuất/giữ/hoàn kho
  getAllTransactions: async () => {
    const response = await inventoryApi.get("/inventory/transactions");
    return response.data;
  },
};
