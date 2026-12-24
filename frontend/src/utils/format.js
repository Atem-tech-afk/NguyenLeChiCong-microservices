/**
 * Các hàm tiện ích định dạng tiền tệ, ngày giờ, trạng thái đơn hàng và trích xuất lỗi API.
 */

/** Định dạng số tiền sang chuỗi tiền tệ Việt Nam (VNĐ). */
export function formatCurrency(amount) {
  if (amount === null || amount === undefined) return "0 đ";
  return Number(amount).toLocaleString("vi-VN") + " đ";
}

/** Định dạng chuỗi thời gian sang định dạng ngày giờ tiếng Việt. */
export function formatDateTime(value) {
  if (!value) return "";
  return new Date(value).toLocaleString("vi-VN");
}

/** Trích xuất thông báo lỗi dễ hiểu từ phản hồi lỗi của Axios/API. */
export function extractApiError(error, fallback = "Đã xảy ra lỗi, vui lòng thử lại!") {
  const data = error?.response?.data;
  if (!data) return fallback;
  if (data.errors && typeof data.errors === "object") {
    const details = Object.values(data.errors).join("; ");
    return details ? `${data.message || "Dữ liệu không hợp lệ"}: ${details}` : data.message || fallback;
  }
  return data.message || fallback;
}

/** Danh sách các trạng thái đơn hàng và nhãn hiển thị tiếng Việt tương ứng. */
export const ORDER_STATUS_OPTIONS = [
  { value: "PENDING", label: "Chờ xử lý" },
  { value: "BREWING_QUEUED", label: "Chờ pha chế" },
  { value: "PREPARING", label: "Đang pha chế" },
  { value: "COMPLETED", label: "Hoàn thành" },
  { value: "PAID", label: "Đã thanh toán" },
  { value: "CANCELLED", label: "Đã hủy" },
];

/** Chuyển đổi mã trạng thái đơn hàng sang nhãn tiếng Việt. */
export function formatOrderStatus(status) {
  const found = ORDER_STATUS_OPTIONS.find((item) => item.value === status);
  return found ? found.label : status || "Không rõ";
}

/** Trả về class CSS badge tương ứng với trạng thái đơn hàng. */
export function getOrderStatusBadgeClass(status) {
  switch (status) {
    case "COMPLETED":
    case "PAID":
      return "badge-success";
    case "PREPARING":
    case "BREWING_QUEUED":
      return "badge-info";
    case "PENDING":
      return "badge-warning";
    case "CANCELLED":
      return "badge-danger";
    default:
      return "badge-info";
  }
}
