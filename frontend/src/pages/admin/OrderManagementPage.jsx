import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/format";

const ORDER_STATUSES = [
  "PENDING",
  "BREWING_QUEUED",
  "PREPARING",
  "COMPLETED",
  "PAID",
  "CANCELLED",
];

export default function OrderManagementPage() {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const fetchOrders = async () => {
    try {
      setLoading(true);
      setError("");
      const data = await orderService.getAll();
      setOrders(data);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách đơn hàng."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  const handleStatusChange = async (orderId, newStatus) => {
    setError("");
    setSuccess("");
    try {
      const updated = await orderService.updateStatus(orderId, newStatus);
      setOrders((prev) => prev.map((o) => (o.id === orderId ? updated : o)));
      if (selectedOrder?.id === orderId) {
        setSelectedOrder(updated);
      }
      setSuccess(`Đã cập nhật trạng thái đơn #${updated.orderCode} -> ${newStatus}`);
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái đơn hàng."));
    }
  };

  const handleDelete = async (orderId) => {
    if (!window.confirm("Bạn có chắc muốn xóa đơn hàng này?")) return;
    setError("");
    setSuccess("");
    try {
      await orderService.remove(orderId);
      setOrders((prev) => prev.filter((o) => o.id !== orderId));
      if (selectedOrder?.id === orderId) {
        setSelectedOrder(null);
      }
      setSuccess("Đã xóa đơn hàng!");
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa đơn hàng."));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Đơn hàng</h1>
        <button type="button" className="btn btn-outline" onClick={fetchOrders}>
          Làm mới
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="table-wrap" style={{ marginBottom: "24px" }}>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Mã đơn</th>
              <th>Khách hàng</th>
              <th>SĐT</th>
              <th>Ngày đặt</th>
              <th>Tổng tiền</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan="8">Đang tải danh sách đơn hàng...</td>
              </tr>
            ) : orders.length === 0 ? (
              <tr>
                <td colSpan="8">Chưa có đơn hàng nào.</td>
              </tr>
            ) : (
              orders.map((order) => (
                <tr key={order.id}>
                  <td>{order.id}</td>
                  <td>
                    <strong>{order.orderCode}</strong>
                  </td>
                  <td>{order.customerName}</td>
                  <td>{order.customerPhone || "-"}</td>
                  <td>{formatDateTime(order.orderDate)}</td>
                  <td>
                    <strong>{formatCurrency(order.totalAmount)}</strong>
                  </td>
                  <td>
                    <select
                      className="form-control"
                      style={{ padding: "5px 8px", minWidth: "150px" }}
                      value={order.status}
                      onChange={(e) => handleStatusChange(order.id, e.target.value)}
                    >
                      {ORDER_STATUSES.map((st) => (
                        <option key={st} value={st}>
                          {st}
                        </option>
                      ))}
                    </select>
                  </td>
                  <td className="actions-cell">
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => setSelectedOrder(order)}
                    >
                      Chi tiết
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => handleDelete(order.id)}
                    >
                      Xóa
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {selectedOrder && (
        <div className="card">
          <div className="page-header" style={{ marginBottom: "12px" }}>
            <h3>Chi tiết đơn hàng #{selectedOrder.orderCode}</h3>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => setSelectedOrder(null)}
            >
              Đóng
            </button>
          </div>
          <p style={{ marginBottom: "12px" }}>
            <strong>Khách hàng:</strong> {selectedOrder.customerName} |{" "}
            <strong>SĐT:</strong> {selectedOrder.customerPhone || "-"} |{" "}
            <strong>Tổng tiền:</strong> {formatCurrency(selectedOrder.totalAmount)}
          </p>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã món</th>
                  <th>Tên món</th>
                  <th>Đơn giá</th>
                  <th>Số lượng</th>
                  <th>Thành tiền</th>
                </tr>
              </thead>
              <tbody>
                {selectedOrder.items?.map((item) => (
                  <tr key={item.id}>
                    <td>{item.menuItemId}</td>
                    <td>{item.itemName}</td>
                    <td>{formatCurrency(item.unitPrice)}</td>
                    <td>{item.quantity}</td>
                    <td>{formatCurrency(item.subtotal)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
