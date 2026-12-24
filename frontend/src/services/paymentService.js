import { paymentApi } from "./api";

// Service giao tiếp với payment-service (Port 8086) để quản lý Thanh toán & Chốt ca
export const paymentService = {
  // Lấy danh sách toàn bộ giao dịch thanh toán
  getAllPayments: async () => {
    const response = await paymentApi.get("/payments");
    return response.data;
  },
  // Lấy các giao dịch thanh toán theo Order ID
  getByOrderId: async (orderId) => {
    const response = await paymentApi.get(`/payments/order/${orderId}`);
    return response.data;
  },
  // Thực hiện thanh toán cho đơn hàng
  pay: async (data) => {
    const response = await paymentApi.post("/payments/pay", data);
    return response.data;
  },
  // Hoàn tiền cho giao dịch theo ID
  refund: async (id, reason) => {
    const response = await paymentApi.post(`/payments/${id}/refund`, { reason });
    return response.data;
  },
  // Ghi nhận biên bản chốt ca (ShiftClosing)
  closeShift: async (data) => {
    const response = await paymentApi.post("/payments/shift/close", data);
    return response.data;
  },
  // Lấy lịch sử các lần chốt ca
  getShiftHistory: async () => {
    const response = await paymentApi.get("/payments/shift/history");
    return response.data;
  },
};
