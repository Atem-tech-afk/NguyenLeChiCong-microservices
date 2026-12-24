import { preparationApi } from "./api";

// Service giao tiếp với preparation-service (Port 8085) để quản lý Phiếu pha chế (Barista)
export const preparationService = {
  // Lấy toàn bộ phiếu pha chế (kể cả đã hoàn thành)
  getAll: async () => {
    const response = await preparationApi.get("/preparations");
    return response.data;
  },
  // Lấy hàng đợi các phiếu đang chờ hoặc đang pha chế
  getQueue: async () => {
    const response = await preparationApi.get("/preparations/queue");
    return response.data;
  },
  // Tạo phiếu pha chế mới
  create: async (data) => {
    const response = await preparationApi.post("/preparations", data);
    return response.data;
  },
  // Phân công Barista phụ trách phiếu pha chế
  assignBarista: async (id, baristaId, baristaName) => {
    const response = await preparationApi.put(`/preparations/${id}/assign`, {
      baristaId,
      baristaName,
    });
    return response.data;
  },
  // Cập nhật trạng thái phiếu (PENDING, PREPARING, READY, COMPLETED)
  updateStatus: async (id, status) => {
    const response = await preparationApi.patch(`/preparations/${id}/status`, { status });
    return response.data;
  },
  // Xóa phiếu pha chế theo ID
  remove: async (id) => {
    await preparationApi.delete(`/preparations/${id}`);
  },
};
