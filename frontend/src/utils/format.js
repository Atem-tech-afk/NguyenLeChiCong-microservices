export function formatCurrency(amount) {
  if (amount === null || amount === undefined) return "0 đ";
  return Number(amount).toLocaleString("vi-VN") + " đ";
}

export function formatDateTime(value) {
  if (!value) return "";
  return new Date(value).toLocaleString("vi-VN");
}

export function extractApiError(error, fallback = "Đã xảy ra lỗi, vui lòng thử lại!") {
  const data = error?.response?.data;
  if (!data) return fallback;
  if (data.errors && typeof data.errors === "object") {
    const details = Object.values(data.errors).join("; ");
    return details ? `${data.message || "Dữ liệu không hợp lệ"}: ${details}` : data.message || fallback;
  }
  return data.message || fallback;
}
