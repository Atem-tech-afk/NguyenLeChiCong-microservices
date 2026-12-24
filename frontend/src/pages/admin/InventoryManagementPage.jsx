import { useEffect, useState } from "react";
import ConfirmModal from "../../components/ConfirmModal";
import { inventoryService } from "../../services/inventoryService";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/format";

const EMPTY_FORM = {
  name: "",
  unit: "kg",
  stockQuantity: "0",
  minStockAlert: "5",
  costPrice: "0",
};

/**
 * Trang quản lý kho nguyên liệu, cảnh báo tồn kho thấp và lịch sử nhập/xuất kho.
 */
export default function InventoryManagementPage() {
  const [tab, setTab] = useState("ingredients"); // "ingredients" | "transactions"
  const [ingredients, setIngredients] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [lowStockList, setLowStockList] = useState([]);

  const [keyword, setKeyword] = useState("");
  const [lowStockOnly, setLowStockOnly] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);

  const [stockAction, setStockAction] = useState(null); // { type: "import" | "export", item }
  const [stockQty, setStockQty] = useState("");
  const [stockReason, setStockReason] = useState("");

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const fetchIngredients = async (targetPage = page) => {
    try {
      setLoading(true);
      setError("");
      const [pageData, lowData] = await Promise.all([
        inventoryService.searchIngredients({
          keyword: keyword.trim() || undefined,
          lowStock: lowStockOnly,
          page: targetPage,
          size: 10,
        }),
        inventoryService.getLowStock(),
      ]);
      setIngredients(pageData.content || []);
      setTotalPages(pageData.totalPages || 0);
      setLowStockList(lowData || []);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách nguyên liệu."));
    } finally {
      setLoading(false);
    }
  };

  const fetchTransactions = async () => {
    try {
      setLoading(true);
      setError("");
      const data = await inventoryService.getAllTransactions();
      setTransactions(data || []);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải lịch sử nhập/xuất kho."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (tab === "ingredients") {
      fetchIngredients(page);
    } else {
      fetchTransactions();
    }
  }, [tab, page, lowStockOnly]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    fetchIngredients(0);
  };

  const handleSaveIngredient = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    const payload = {
      name: form.name,
      unit: form.unit,
      stockQuantity: Number(form.stockQuantity),
      minStockAlert: Number(form.minStockAlert),
      costPrice: Number(form.costPrice),
    };
    try {
      if (editingId) {
        await inventoryService.updateIngredient(editingId, payload);
        setSuccess(`Đã cập nhật nguyên liệu "${payload.name}"`);
      } else {
        await inventoryService.createIngredient(payload);
        setSuccess(`Đã thêm nguyên liệu "${payload.name}"`);
      }
      setShowForm(false);
      setEditingId(null);
      setForm(EMPTY_FORM);
      fetchIngredients(page);
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu nguyên liệu."));
    }
  };

  const handleStockSubmit = async (e) => {
    e.preventDefault();
    if (!stockAction) return;
    setError("");
    setSuccess("");
    try {
      const payload = {
        ingredientId: stockAction.item.id,
        quantity: Number(stockQty),
        reason: stockReason || (stockAction.type === "import" ? "Nhập kho" : "Xuất kho"),
      };
      if (stockAction.type === "import") {
        await inventoryService.importStock(payload);
        setSuccess(`Đã nhập ${stockQty} ${stockAction.item.unit} cho "${stockAction.item.name}"`);
      } else {
        await inventoryService.exportStock(payload);
        setSuccess(`Đã xuất ${stockQty} ${stockAction.item.unit} cho "${stockAction.item.name}"`);
      }
      setStockAction(null);
      setStockQty("");
      setStockReason("");
      fetchIngredients(page);
    } catch (err) {
      setError(extractApiError(err, "Không thể thực hiện giao dịch kho."));
    }
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      await inventoryService.removeIngredient(deleteTarget.id);
      setSuccess(`Đã xóa nguyên liệu "${deleteTarget.name}"`);
      setDeleteTarget(null);
      fetchIngredients(page);
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa nguyên liệu."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Kho Nguyên liệu</h1>
        <div style={{ display: "flex", gap: "8px" }}>
          <button
            type="button"
            className={`btn ${tab === "ingredients" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setTab("ingredients")}
          >
            Nguyên liệu
          </button>
          <button
            type="button"
            className={`btn ${tab === "transactions" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setTab("transactions")}
          >
            Lịch sử nhập/xuất
          </button>
        </div>
      </div>

      {lowStockList.length > 0 && (
        <div className="alert alert-error" style={{ marginBottom: "16px" }}>
          <strong>Cảnh báo tồn kho thấp ({lowStockList.length} nguyên liệu):</strong>{" "}
          {lowStockList.map((i) => `${i.name} (${i.stockQuantity} ${i.unit})`).join(", ")}
        </div>
      )}

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {tab === "ingredients" ? (
        <>
          <div style={{ display: "flex", justifyContent: "space-between", flexWrap: "wrap", gap: "12px", marginBottom: "16px" }}>
            <form onSubmit={handleSearchSubmit} style={{ display: "flex", gap: "8px", flexWrap: "wrap", alignItems: "center" }}>
              <input
                type="text"
                className="form-control"
                style={{ width: "220px" }}
                placeholder="Tìm tên nguyên liệu..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
              />
              <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                <input
                  type="checkbox"
                  checked={lowStockOnly}
                  onChange={(e) => {
                    setLowStockOnly(e.target.checked);
                    setPage(0);
                  }}
                />
                Chỉ hiện sắp hết hàng
              </label>
              <button type="submit" className="btn btn-outline">
                Tìm kiếm
              </button>
            </form>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => {
                setEditingId(null);
                setForm(EMPTY_FORM);
                setShowForm((v) => !v);
              }}
            >
              {showForm ? "Đóng form" : "+ Thêm nguyên liệu"}
            </button>
          </div>

          {showForm && (
            <form onSubmit={handleSaveIngredient} className="card" style={{ padding: "16px", marginBottom: "20px" }}>
              <h3 style={{ marginTop: 0 }}>{editingId ? "Cập nhật nguyên liệu" : "Thêm nguyên liệu mới"}</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(170px, 1fr))", gap: "12px" }}>
                <div>
                  <label>Tên nguyên liệu *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={form.name}
                    onChange={(e) => setForm({ ...form, name: e.target.value })}
                  />
                </div>
                <div>
                  <label>Đơn vị *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={form.unit}
                    onChange={(e) => setForm({ ...form, unit: e.target.value })}
                  />
                </div>
                <div>
                  <label>Tồn kho</label>
                  <input
                    type="number"
                    step="0.01"
                    className="form-control"
                    required
                    value={form.stockQuantity}
                    onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })}
                  />
                </div>
                <div>
                  <label>Ngưỡng cảnh báo</label>
                  <input
                    type="number"
                    step="0.01"
                    className="form-control"
                    required
                    value={form.minStockAlert}
                    onChange={(e) => setForm({ ...form, minStockAlert: e.target.value })}
                  />
                </div>
                <div>
                  <label>Giá vốn</label>
                  <input
                    type="number"
                    step="100"
                    className="form-control"
                    required
                    value={form.costPrice}
                    onChange={(e) => setForm({ ...form, costPrice: e.target.value })}
                  />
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

          {stockAction && (
            <form onSubmit={handleStockSubmit} className="card" style={{ padding: "16px", marginBottom: "20px" }}>
              <h3 style={{ marginTop: 0 }}>
                {stockAction.type === "import" ? "Nhập kho" : "Xuất kho"} — {stockAction.item.name}
              </h3>
              <div style={{ display: "flex", gap: "12px", flexWrap: "wrap", alignItems: "end" }}>
                <div>
                  <label>Số lượng ({stockAction.item.unit}) *</label>
                  <input
                    type="number"
                    step="0.01"
                    min="0.01"
                    className="form-control"
                    required
                    value={stockQty}
                    onChange={(e) => setStockQty(e.target.value)}
                  />
                </div>
                <div style={{ flex: "1 1 240px" }}>
                  <label>Lý do</label>
                  <input
                    type="text"
                    className="form-control"
                    value={stockReason}
                    onChange={(e) => setStockReason(e.target.value)}
                    placeholder="VD: Nhập hàng đầu tuần"
                  />
                </div>
                <button type="submit" className="btn btn-primary">
                  Xác nhận
                </button>
                <button type="button" className="btn btn-outline" onClick={() => setStockAction(null)}>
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
                  <th>Tên nguyên liệu</th>
                  <th>Đơn vị</th>
                  <th>Tồn kho</th>
                  <th>Cảnh báo tối thiểu</th>
                  <th>Giá vốn</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="7">Đang tải dữ liệu kho...</td>
                  </tr>
                ) : ingredients.length === 0 ? (
                  <tr>
                    <td colSpan="7">Không tìm thấy nguyên liệu nào.</td>
                  </tr>
                ) : (
                  ingredients.map((item) => {
                    const isLow = Number(item.stockQuantity) <= Number(item.minStockAlert);
                    return (
                      <tr key={item.id}>
                        <td>{item.id}</td>
                        <td>
                          <strong>{item.name}</strong>{" "}
                          {isLow && <span className="badge badge-danger">Sắp hết</span>}
                        </td>
                        <td>{item.unit}</td>
                        <td>
                          <strong>{item.stockQuantity}</strong>
                        </td>
                        <td>{item.minStockAlert}</td>
                        <td>{formatCurrency(item.costPrice)}</td>
                        <td className="actions-cell">
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => setStockAction({ type: "import", item })}
                          >
                            + Nhập
                          </button>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => setStockAction({ type: "export", item })}
                          >
                            - Xuất
                          </button>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => {
                              setEditingId(item.id);
                              setForm({
                                name: item.name,
                                unit: item.unit,
                                stockQuantity: item.stockQuantity,
                                minStockAlert: item.minStockAlert,
                                costPrice: item.costPrice,
                              });
                              setShowForm(true);
                            }}
                          >
                            Sửa
                          </button>
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => setDeleteTarget(item)}
                          >
                            Xóa
                          </button>
                        </td>
                      </tr>
                    );
                  })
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
        </>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>ID Nguyên liệu</th>
                <th>Loại</th>
                <th>Số lượng</th>
                <th>Order ID</th>
                <th>Lý do</th>
                <th>Thời gian</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="7">Đang tải lịch sử giao dịch...</td>
                </tr>
              ) : transactions.length === 0 ? (
                <tr>
                  <td colSpan="7">Chưa có giao dịch kho nào.</td>
                </tr>
              ) : (
                transactions.map((tx) => (
                  <tr key={tx.id}>
                    <td>{tx.id}</td>
                    <td>{tx.ingredientId}</td>
                    <td>
                      <span
                        className={`badge ${
                          tx.transactionType === "IMPORT" || tx.transactionType === "RESTORE"
                            ? "badge-success"
                            : "badge-warning"
                        }`}
                      >
                        {tx.transactionType}
                      </span>
                    </td>
                    <td>{tx.quantity}</td>
                    <td>{tx.orderId || "-"}</td>
                    <td>{tx.reason || "-"}</td>
                    <td>{formatDateTime(tx.createdAt)}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmModal
        isOpen={Boolean(deleteTarget)}
        title="Xác nhận xóa nguyên liệu"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa nguyên liệu "${deleteTarget.name}"?`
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
