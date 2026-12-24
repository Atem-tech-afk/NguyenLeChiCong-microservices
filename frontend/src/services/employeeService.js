import { employeeApi } from "./api";

// Service giao tiếp với employee-service (Port 8087) để quản lý Nhân viên & Ca làm việc
export const employeeService = {
  // Lấy toàn bộ danh sách nhân viên
  getAll: async () => {
    const response = await employeeApi.get("/employees");
    return response.data;
  },
  // Lọc nhân viên theo vai trò (MANAGER, CASHIER, BARISTA, STAFF)
  getByRole: async (role) => {
    const response = await employeeApi.get(`/employees/role/${role}`);
    return response.data;
  },
  // Thêm nhân viên mới
  create: async (data) => {
    const response = await employeeApi.post("/employees", data);
    return response.data;
  },
  // Cập nhật thông tin nhân viên
  update: async (id, data) => {
    const response = await employeeApi.put(`/employees/${id}`, data);
    return response.data;
  },
  // Cập nhật trạng thái làm việc của nhân viên (ACTIVE / INACTIVE)
  updateStatus: async (id, status) => {
    const response = await employeeApi.patch(`/employees/${id}/status`, { status });
    return response.data;
  },
  // Xóa nhân viên theo ID
  remove: async (id) => {
    await employeeApi.delete(`/employees/${id}`);
  },
  // Lấy toàn bộ lịch ca làm việc
  getAllShifts: async () => {
    const response = await employeeApi.get("/employees/shifts");
    return response.data;
  },
  // Xếp ca làm việc mới cho nhân viên
  scheduleShift: async (data) => {
    const response = await employeeApi.post("/employees/shifts", data);
    return response.data;
  },
  // Cập nhật trạng thái ca làm (SCHEDULED, PRESENT, ABSENT)
  updateShiftStatus: async (shiftId, status) => {
    const response = await employeeApi.patch(`/employees/shifts/${shiftId}/status`, { status });
    return response.data;
  },
  // Xóa ca làm việc theo ID
  removeShift: async (shiftId) => {
    await employeeApi.delete(`/employees/shifts/${shiftId}`);
  },
};
