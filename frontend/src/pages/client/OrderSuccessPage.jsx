import { Link, useLocation } from "react-router-dom";
import {
  formatCurrency,
  formatDateTime,
  formatOrderStatus,
  getOrderStatusBadgeClass,
} from "../../utils/format";

/**
 * Trang xác nhận đặt hàng thành công, hiển thị mã đơn, chi tiết món và tổng tiền.
 */
export default function OrderSuccessPage() {
  const location = useLocation();
  const order = location.state?.order;

  if (!order) {
    return (
      <div className="card" style={{ maxWidth: "600px", margin: "0 auto" }}>
        <h2>Chưa có thông tin đơn hàng</h2>
        <p style={{ color: "var(--text-muted)", margin: "12px 0" }}>
          Bạn có thể quay lại thực đơn để chọn món và đặt hàng mới.
        </p>
        <Link to="/menu" className="btn btn-primary">
          Quay lại thực đơn
        </Link>
      </div>
    );
  }

  return (
    <div className="card" style={{ maxWidth: "700px", margin: "0 auto" }}>
      <div className="alert alert-success">
        <strong>Đặt hàng thành công!</strong> Cảm ơn bạn đã đặt món tại An Nhiên
        Coffee &amp; Tea. Đơn hàng của bạn đang được chuẩn bị.
      </div>

      <h2 style={{ marginBottom: "14px" }}>Chi tiết đơn hàng #{order.orderCode}</h2>

      <div style={{ display: "grid", gap: "6px", marginBottom: "18px" }}>
        <div>
          <strong>Khách hàng:</strong> {order.customerName}
        </div>
        {order.customerPhone && (
          <div>
            <strong>Số điện thoại:</strong> {order.customerPhone}
          </div>
        )}
        <div>
          <strong>Thời gian đặt:</strong> {formatDateTime(order.orderDate)}
        </div>
        <div>
          <strong>Trạng thái:</strong>{" "}
          <span className={`badge ${getOrderStatusBadgeClass(order.status)}`}>
            {formatOrderStatus(order.status)}
          </span>
        </div>
      </div>

      <div className="table-wrap" style={{ marginBottom: "18px" }}>
        <table>
          <thead>
            <tr>
              <th>Tên món</th>
              <th>Đơn giá</th>
              <th>SL</th>
              <th>Thành tiền</th>
            </tr>
          </thead>
          <tbody>
            {order.items?.map((item) => (
              <tr key={item.id}>
                <td>{item.itemName}</td>
                <td>{formatCurrency(item.unitPrice)}</td>
                <td>{item.quantity}</td>
                <td>{formatCurrency(item.subtotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: "20px",
          fontSize: "1.15rem",
        }}
      >
        <strong>Tổng thanh toán:</strong>
        <strong style={{ color: "var(--danger)" }}>
          {formatCurrency(order.totalAmount)}
        </strong>
      </div>

      <div style={{ display: "flex", gap: "12px" }}>
        <Link to="/menu" className="btn btn-primary">
          Tiếp tục đặt món
        </Link>
        <Link to="/admin/orders" className="btn btn-outline">
          Xem trong Admin
        </Link>
      </div>
    </div>
  );
}
