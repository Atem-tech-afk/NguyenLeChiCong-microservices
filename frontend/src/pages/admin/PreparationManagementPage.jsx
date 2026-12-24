import { useEffect, useState } from "react";
import ConfirmModal from "../../components/ConfirmModal";
import { preparationService } from "../../services/preparationService";
import { extractApiError, formatDateTime } from "../../utils/format";

const PREP_STATUS_OPTIONS = [
  { value: "WAITING", label: "Chờ pha chế" },
  { value: "BREWING", label: "Đang pha chế" },
  { value: "COMPLETED", label: "Hoàn thành" },
  { value: "CANCELLED", label: "Đã hủy" },
];

/** Xác định class CSS badge hiển thị theo trạng thái phiếu pha chế. */
function getPrepBadgeClass(status) {
  switch (status) {
    case "COMPLETED":
    case "READY":
      return "badge-success";
    case "BREWING":
    case "PREPARING":
      return "badge-info";
    case "CANCELLED":
      return "badge-danger";
    default:
      return "badge-warning";
  }
}

/**
 * Trang quản lý pha chế (Barista): theo dõi hàng đợi, phân công barista và cập nhật trạng thái phiếu.
 */
export default function PreparationManagementPage() {
  const [tickets, setTickets] = useState([]);
  const [viewMode, setViewMode] = useState("queue"); // "queue" | "all"
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const [assignTicket, setAssignTicket] = useState(null);
  const [baristaId, setBaristaId] = useState("");
  const [baristaName, setBaristaName] = useState("");

  const [showCreateForm, setShowCreateForm] = useState(false);
  const [createForm, setCreateForm] = useState({
    orderId: "",
    orderCode: "",
    itemsSummary: "",
    note: "",
  });

  const fetchTickets = async (mode = viewMode) => {
    try {
      setLoading(true);
      setError("");
      const data =
        mode === "queue"
          ? await preparationService.getQueue()
          : await preparationService.getAll();
      setTickets(data);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách phiếu pha chế."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTickets(viewMode);
  }, [viewMode]);

  const handleStatusChange = async (id, status) => {
    setError("");
    setSuccess("");
    try {
      const updated = await preparationService.updateStatus(id, status);
      setTickets((prev) => prev.map((t) => (t.id === id ? updated : t)));
      setSuccess(`Đã cập nhật phiếu #${updated.orderCode} → ${status}`);
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái pha chế."));
    }
  };

  const handleAssignSubmit = async (e) => {
    e.preventDefault();
    if (!assignTicket) return;
    setError("");
    setSuccess("");
    try {
      const updated = await preparationService.assignBarista(
        assignTicket.id,
        baristaId ? Number(baristaId) : null,
        baristaName
      );
      setTickets((prev) => prev.map((t) => (t.id === updated.id ? updated : t)));
      setSuccess(`Đã phân công Barista cho phiếu #${updated.orderCode}`);
      setAssignTicket(null);
      setBaristaId("");
      setBaristaName("");
    } catch (err) {
      setError(extractApiError(err, "Không thể phân công Barista."));
    }
  };

  const handleCreateSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      const created = await preparationService.create({
        orderId: Number(createForm.orderId),
        orderCode: createForm.orderCode.trim(),
        itemsSummary: createForm.itemsSummary.trim(),
        status: "WAITING",
        baristaId: null,
        baristaName: null,
        note: createForm.note.trim() || null,
      });
      setTickets((prev) => [created, ...prev]);
      setSuccess(`Đã tạo phiếu pha chế cho đơn #${created.orderCode}`);
      setCreateForm({ orderId: "", orderCode: "", itemsSummary: "", note: "" });
      setShowCreateForm(false);
    } catch (err) {
      setError(extractApiError(err, "Không thể tạo phiếu pha chế."));
    }
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      await preparationService.remove(deleteTarget.id);
      setTickets((prev) => prev.filter((t) => t.id !== deleteTarget.id));
      setSuccess(`Đã xóa phiếu #${deleteTarget.orderCode}!`);
      setDeleteTarget(null);
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa phiếu pha chế."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Pha chế (Barista)</h1>
        <div style={{ display: "flex", gap: "8px" }}>
          <button
            type="button"
            className={`btn ${viewMode === "queue" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setViewMode("queue")}
          >
            Hàng đợi đang xử lý
          </button>
          <button
            type="button"
            className={`btn ${viewMode === "all" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setViewMode("all")}
          >
            Tất cả phiếu
          </button>
          <button type="button" className="btn btn-outline" onClick={() => fetchTickets()}>
            Làm mới
          </button>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setShowCreateForm((v) => !v)}
          >
            {showCreateForm ? "Đóng form" : "+ Tạo phiếu"}
          </button>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {showCreateForm && (
        <form
          onSubmit={handleCreateSubmit}
          className="card"
          style={{ padding: "16px", marginBottom: "20px" }}
        >
          <h3 style={{ marginTop: 0 }}>Tạo phiếu pha chế mới</h3>
          <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px" }}>
            <div>
              <label>Order ID *</label>
              <input
                type="number"
                className="form-control"
                required
                value={createForm.orderId}
                onChange={(e) => setCreateForm({ ...createForm, orderId: e.target.value })}
              />
            </div>
            <div>
              <label>Mã đơn *</label>
              <input
                type="text"
                className="form-control"
                required
                value={createForm.orderCode}
                onChange={(e) => setCreateForm({ ...createForm, orderCode: e.target.value })}
              />
            </div>
            <div>
              <label>Món cần pha *</label>
              <input
                type="text"
                className="form-control"
                required
                value={createForm.itemsSummary}
                onChange={(e) => setCreateForm({ ...createForm, itemsSummary: e.target.value })}
                placeholder="VD: 2x Trà sữa, 1x Cà phê đen"
              />
            </div>
            <div>
              <label>Ghi chú</label>
              <input
                type="text"
                className="form-control"
                value={createForm.note}
                onChange={(e) => setCreateForm({ ...createForm, note: e.target.value })}
              />
            </div>
          </div>
          <div style={{ marginTop: "12px", display: "flex", gap: "8px" }}>
            <button type="submit" className="btn btn-primary">
              Lưu phiếu
            </button>
            <button type="button" className="btn btn-outline" onClick={() => setShowCreateForm(false)}>
              Hủy
            </button>
          </div>
        </form>
      )}

      {assignTicket && (
        <form
          onSubmit={handleAssignSubmit}
          className="card"
          style={{ padding: "16px", marginBottom: "20px" }}
        >
          <h3 style={{ marginTop: 0 }}>Phân công Barista — Đơn #{assignTicket.orderCode}</h3>
          <div style={{ display: "flex", gap: "12px", flexWrap: "wrap", alignItems: "end" }}>
            <div style={{ flex: "1 1 160px" }}>
              <label>ID Barista</label>
              <input
                type="number"
                className="form-control"
                value={baristaId}
                onChange={(e) => setBaristaId(e.target.value)}
                placeholder="VD: 1"
              />
            </div>
            <div style={{ flex: "2 1 240px" }}>
              <label>Tên Barista</label>
              <input
                type="text"
                className="form-control"
                value={baristaName}
                onChange={(e) => setBaristaName(e.target.value)}
                placeholder="VD: Nguyễn Văn A"
                required
              />
            </div>
            <button type="submit" className="btn btn-primary">
              Lưu phân công
            </button>
            <button
              type="button"
              className="btn btn-outline"
              onClick={() => setAssignTicket(null)}
            >
              Hủy
            </button>
          </div>
        </form>
      )}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Mã đơn</th>
              <th>Món cần pha</th>
              <th>Barista</th>
              <th>Ghi chú</th>
              <th>Cập nhật</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan="8">Đang tải hàng đợi pha chế...</td>
              </tr>
            ) : tickets.length === 0 ? (
              <tr>
                <td colSpan="8">Không có phiếu pha chế nào.</td>
              </tr>
            ) : (
              tickets.map((t) => (
                <tr key={t.id}>
                  <td>{t.id}</td>
                  <td style={{ whiteSpace: "nowrap" }}>
                    <strong>{t.orderCode || `#${t.orderId}`}</strong>
                  </td>
                  <td style={{ minWidth: "200px" }}>{t.itemsSummary}</td>
                  <td style={{ whiteSpace: "nowrap" }}>
                    {t.baristaName || (
                      <span style={{ color: "var(--text-muted)" }}>Chưa phân công</span>
                    )}
                  </td>
                  <td>{t.note || "-"}</td>
                  <td style={{ whiteSpace: "nowrap" }}>
                    {formatDateTime(t.completedTime || t.startTime || t.receivedTime)}
                  </td>
                  <td>
                    <div style={{ display: "flex", alignItems: "center", gap: "8px", whiteSpace: "nowrap" }}>
                      <span className={`badge ${getPrepBadgeClass(t.status)}`}>
                        {t.status}
                      </span>
                      <select
                        className="form-control"
                        style={{ padding: "5px 8px", width: "auto", minWidth: "135px" }}
                        value={t.status}
                        onChange={(e) => handleStatusChange(t.id, e.target.value)}
                      >
                        {PREP_STATUS_OPTIONS.map((opt) => (
                          <option key={opt.value} value={opt.value}>
                            {opt.label}
                          </option>
                        ))}
                      </select>
                    </div>
                  </td>
                  <td>
                    <div style={{ display: "flex", gap: "6px", whiteSpace: "nowrap" }}>
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        onClick={() => {
                          setAssignTicket(t);
                          setBaristaId(t.baristaId || "");
                          setBaristaName(t.baristaName || "");
                        }}
                      >
                        Phân công
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => setDeleteTarget(t)}
                      >
                        Xóa
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <ConfirmModal
        isOpen={Boolean(deleteTarget)}
        title="Xác nhận xóa phiếu pha chế"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa phiếu pha chế cho đơn "${deleteTarget.orderCode}"?`
            : ""
        }
        confirmText="Xóa"
        loading={deleting}
        onConfirm={handleConfirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
