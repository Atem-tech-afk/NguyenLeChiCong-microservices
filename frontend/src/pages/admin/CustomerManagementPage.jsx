import { useEffect, useState } from "react";
import ConfirmModal from "../../components/ConfirmModal";
import { customerService } from "../../services/customerService";
import { extractApiError } from "../../utils/format";

const EMPTY_FORM = {
  fullName: "",
  phoneNumber: "",
  email: "",
  address: "",
  loyaltyPoints: "0",
  membershipTier: "BRONZE",
};

const TIER_OPTIONS = ["BRONZE", "SILVER", "GOLD", "PLATINUM"];

/**
 * Trang quản lý khách hàng và điểm tích lũy thành viên (tìm kiếm, lọc hạng, cộng điểm, CRUD).
 */
export default function CustomerManagementPage() {
  const [customers, setCustomers] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [tierFilter, setTierFilter] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);

  const [pointsTarget, setPointsTarget] = useState(null);
  const [pointsDelta, setPointsDelta] = useState("10");

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const fetchCustomers = async (targetPage = page) => {
    try {
      setLoading(true);
      setError("");
      const data = await customerService.search({
        keyword: keyword.trim() || undefined,
        tier: tierFilter || undefined,
        page: targetPage,
        size: 10,
      });
      setCustomers(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách khách hàng."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCustomers(page);
  }, [page, tierFilter]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchCustomers(0);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    const payload = {
      fullName: form.fullName,
      phoneNumber: form.phoneNumber,
      email: form.email || null,
      address: form.address || null,
      loyaltyPoints: Number(form.loyaltyPoints || 0),
      membershipTier: form.membershipTier,
    };
    try {
      if (editingId) {
        await customerService.update(editingId, payload);
        setSuccess(`Đã cập nhật khách hàng "${payload.fullName}"`);
      } else {
        await customerService.create(payload);
        setSuccess(`Đã thêm khách hàng "${payload.fullName}"`);
      }
      setShowForm(false);
      setEditingId(null);
      setForm(EMPTY_FORM);
      fetchCustomers(page);
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu thông tin khách hàng."));
    }
  };

  const handleAddPoints = async (e) => {
    e.preventDefault();
    if (!pointsTarget) return;
    setError("");
    setSuccess("");
    try {
      const updated = await customerService.addPoints(pointsTarget.id, Number(pointsDelta));
      setCustomers((prev) => prev.map((c) => (c.id === updated.id ? updated : c)));
      setSuccess(`Đã cộng ${pointsDelta} điểm cho "${updated.fullName}"`);
      setPointsTarget(null);
    } catch (err) {
      setError(extractApiError(err, "Không thể cộng điểm tích lũy."));
    }
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      await customerService.remove(deleteTarget.id);
      setSuccess(`Đã xóa khách hàng "${deleteTarget.fullName}"`);
      setDeleteTarget(null);
      fetchCustomers(page);
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa khách hàng."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Khách hàng & Tích điểm</h1>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => {
            setEditingId(null);
            setForm(EMPTY_FORM);
            setShowForm((v) => !v);
          }}
        >
          {showForm ? "Đóng form" : "+ Thêm khách hàng"}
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
          placeholder="Tìm tên, SĐT, email..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <select
          className="form-control"
          style={{ width: "180px" }}
          value={tierFilter}
          onChange={(e) => {
            setTierFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="">Tất cả hạng</option>
          {TIER_OPTIONS.map((t) => (
            <option key={t} value={t}>
              {t}
            </option>
          ))}
        </select>
        <button type="submit" className="btn btn-outline">
          Tìm kiếm
        </button>
      </form>

      {showForm && (
        <form onSubmit={handleSave} className="card" style={{ padding: "16px", marginBottom: "20px" }}>
          <h3 style={{ marginTop: 0 }}>{editingId ? "Cập nhật khách hàng" : "Thêm khách hàng mới"}</h3>
          <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px" }}>
            <div>
              <label>Họ tên *</label>
              <input
                type="text"
                className="form-control"
                required
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              />
            </div>
            <div>
              <label>Số điện thoại *</label>
              <input
                type="text"
                className="form-control"
                required
                value={form.phoneNumber}
                onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
              />
            </div>
            <div>
              <label>Email</label>
              <input
                type="email"
                className="form-control"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
              />
            </div>
            <div>
              <label>Địa chỉ</label>
              <input
                type="text"
                className="form-control"
                value={form.address}
                onChange={(e) => setForm({ ...form, address: e.target.value })}
              />
            </div>
            <div>
              <label>Điểm tích lũy</label>
              <input
                type="number"
                className="form-control"
                value={form.loyaltyPoints}
                onChange={(e) => setForm({ ...form, loyaltyPoints: e.target.value })}
              />
            </div>
            <div>
              <label>Hạng thành viên</label>
              <select
                className="form-control"
                value={form.membershipTier}
                onChange={(e) => setForm({ ...form, membershipTier: e.target.value })}
              >
                {TIER_OPTIONS.map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div style={{ marginTop: "12px", display: "flex", gap: "8px" }}>
            <button type="submit" className="btn btn-primary">
              Lưu
            </button>
            <button type="button" className="btn btn-outline" onClick={() => setShowForm(false)}>
              Hủy
            </button>
          </div>
        </form>
      )}

      {pointsTarget && (
        <form onSubmit={handleAddPoints} className="card" style={{ padding: "16px", marginBottom: "20px" }}>
          <h3 style={{ marginTop: 0 }}>Cộng điểm cho: {pointsTarget.fullName}</h3>
          <div style={{ display: "flex", gap: "12px", alignItems: "end" }}>
            <div>
              <label>Số điểm cộng</label>
              <input
                type="number"
                className="form-control"
                required
                value={pointsDelta}
                onChange={(e) => setPointsDelta(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary">
              Cộng điểm
            </button>
            <button type="button" className="btn btn-outline" onClick={() => setPointsTarget(null)}>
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
              <th>Họ tên</th>
              <th>SĐT</th>
              <th>Email</th>
              <th>Địa chỉ</th>
              <th>Điểm</th>
              <th>Hạng</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan="8">Đang tải danh sách khách hàng...</td>
              </tr>
            ) : customers.length === 0 ? (
              <tr>
                <td colSpan="8">Không có khách hàng nào.</td>
              </tr>
            ) : (
              customers.map((c) => (
                <tr key={c.id}>
                  <td>{c.id}</td>
                  <td>
                    <strong>{c.fullName}</strong>
                  </td>
                  <td>{c.phoneNumber}</td>
                  <td>{c.email || "-"}</td>
                  <td>{c.address || "-"}</td>
                  <td>
                    <strong>{c.loyaltyPoints}</strong>
                  </td>
                  <td>
                    <span className="badge badge-info">{c.membershipTier}</span>
                  </td>
                  <td className="actions-cell">
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => {
                        setPointsTarget(c);
                        setPointsDelta("10");
                      }}
                    >
                      + Điểm
                    </button>
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => {
                        setEditingId(c.id);
                        setForm({
                          fullName: c.fullName,
                          phoneNumber: c.phoneNumber,
                          email: c.email || "",
                          address: c.address || "",
                          loyaltyPoints: c.loyaltyPoints,
                          membershipTier: c.membershipTier,
                        });
                        setShowForm(true);
                      }}
                    >
                      Sửa
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => setDeleteTarget(c)}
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
        <div style={{ display: "flex", gap: "8px", marginTop: "16px", justifyContent: "center" }}>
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

      <ConfirmModal
        isOpen={Boolean(deleteTarget)}
        title="Xác nhận xóa khách hàng"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa khách hàng "${deleteTarget.fullName}"?`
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
