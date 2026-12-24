import { useEffect, useState } from "react";
import ConfirmModal from "../../components/ConfirmModal";
import { orderService } from "../../services/orderService";
import {
  extractApiError,
  formatCurrency,
  formatDateTime,
  formatOrderStatus,
  ORDER_STATUS_OPTIONS,
} from "../../utils/format";

/**
 * Trang quản lý đơn hàng: tìm kiếm, lọc theo trạng thái, xem chi tiết và cập nhật trạng thái đơn.
 */
export default function OrderManagementPage() {
  const [orders, setOrders] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [statusFilter, setStatusFilter] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [deleting, setDeleting] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const fetchOrders = async (targetPage = page) => {
    try {
      setLoading(true);
      setError("");
      const data = await orderService.search({
        keyword: keyword.trim() || undefined,
        status: statusFilter || undefined,
        page: targetPage,
        size: 10,
      });
      setOrders(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách đơn hàng."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders(page);
  }, [page, statusFilter]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchOrders(0);
  };

  const handleStatusChange = async (orderId, newStatus) => {
    setError("");
    setSuccess("");
    try {
      const updated = await orderService.updateStatus(orderId, newStatus);
      setOrders((prev) => prev.map((o) => (o.id === orderId ? updated : o)));
      if (selectedOrder?.id === orderId) {
        setSelectedOrder(updated);
      }
      setSuccess(
        `Đã cập nhật trạng thái đơn #${updated.orderCode} → ${formatOrderStatus(newStatus)}`
      );
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái đơn hàng."));
    }
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      await orderService.remove(deleteTarget.id);
      setOrders((prev) => prev.filter((o) => o.id !== deleteTarget.id));
      if (selectedOrder?.id === deleteTarget.id) {
        setSelectedOrder(null);
      }
      setSuccess(`Đã xóa đơn hàng #${deleteTarget.orderCode}!`);
      setDeleteTarget(null);
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa đơn hàng."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Đơn hàng</h1>
        <button type="button" className="btn btn-outline" onClick={() => fetchOrders(page)}>
          Làm mới
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <form
        onSubmit={handleSearch}
        style={{ display: "flex", gap: "8px", flexWrap: "wrap", marginBottom: "16px" }}
      >
        <input
          type="text"
          className="form-control"
          style={{ width: "240px" }}
          placeholder="Tìm mã đơn, tên KH, SĐT..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <select
          className="form-control"
          style={{ width: "180px" }}
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="">Tất cả trạng thái</option>
          {ORDER_STATUS_OPTIONS.map((st) => (
            <option key={st.value} value={st.value}>
              {st.label}
            </option>
          ))}
        </select>
        <button type="submit" className="btn btn-outline">
          Tìm kiếm
        </button>
      </form>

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
                      {ORDER_STATUS_OPTIONS.map((st) => (
                        <option key={st.value} value={st.value}>
                          {st.label}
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
                      onClick={() => setDeleteTarget(order)}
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

      {totalPages > 1 && (
        <div style={{ display: "flex", gap: "8px", marginBottom: "20px", justifyContent: "center" }}>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={page <= 0}
            onClick={() => setPage((p) => p - 1)}
          >
            Trang trước
          </button>
          <span style={{ alignSelf: "center" }}>
            Trang {page + 1} / {totalPages}
          </span>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={page + 1 >= totalPages}
            onClick={() => setPage((p) => p + 1)}
          >
            Trang sau
          </button>
        </div>
      )}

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

      <ConfirmModal
        isOpen={Boolean(deleteTarget)}
        title="Xác nhận xóa đơn hàng"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa đơn hàng #${deleteTarget.orderCode}? Hành động này không thể hoàn tác.`
            : ""
        }
        confirmText="Xóa đơn hàng"
        loading={deleting}
        onConfirm={handleConfirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
