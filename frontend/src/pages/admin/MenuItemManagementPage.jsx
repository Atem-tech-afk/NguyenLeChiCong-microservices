import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import ConfirmModal from "../../components/ConfirmModal";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { extractApiError, formatCurrency } from "../../utils/format";

/**
 * Trang quản lý thực đơn: tìm kiếm, lọc theo danh mục/trạng thái, thêm, sửa và xóa món.
 */
export default function MenuItemManagementPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [categoryFilter, setCategoryFilter] = useState("");
  const [availableFilter, setAvailableFilter] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [deleting, setDeleting] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(location.state?.success || "");

  const fetchData = async (targetPage = page) => {
    try {
      setLoading(true);
      setError("");
      const data = await menuItemService.search({
        keyword: keyword.trim() || undefined,
        categoryId: categoryFilter ? Number(categoryFilter) : undefined,
        available: availableFilter === "" ? undefined : availableFilter === "true",
        page: targetPage,
        size: 10,
      });
      setItems(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải dữ liệu thực đơn."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    categoryService.getAll().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    fetchData(page);
  }, [page, categoryFilter, availableFilter]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchData(0);
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      await menuItemService.remove(deleteTarget.id);
      setSuccess(`Đã xóa món "${deleteTarget.name}" khỏi thực đơn!`);
      setDeleteTarget(null);
      await fetchData();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa món."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Thực đơn</h1>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => navigate("/admin/menu-items/new")}
        >
          + Thêm món mới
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
          placeholder="Tìm tên món..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <select
          className="form-control"
          style={{ width: "180px" }}
          value={categoryFilter}
          onChange={(e) => {
            setCategoryFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="">Tất cả danh mục</option>
          {categories.map((cat) => (
            <option key={cat.id} value={cat.id}>
              {cat.name}
            </option>
          ))}
        </select>
        <select
          className="form-control"
          style={{ width: "170px" }}
          value={availableFilter}
          onChange={(e) => {
            setAvailableFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="">Tất cả trạng thái</option>
          <option value="true">Đang bán</option>
          <option value="false">Tạm hết</option>
        </select>
        <button type="submit" className="btn btn-outline">
          Tìm kiếm
        </button>
      </form>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Ảnh</th>
              <th>Tên món</th>
              <th>Danh mục</th>
              <th>Giá</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan="7">Đang tải dữ liệu...</td>
              </tr>
            ) : items.length === 0 ? (
              <tr>
                <td colSpan="7">Chưa có món nào.</td>
              </tr>
            ) : (
              items.map((item) => (
                <tr key={item.id}>
                  <td>{item.id}</td>
                  <td>
                    {item.imageUrl ? (
                      <img
                        src={item.imageUrl}
                        alt={item.name}
                        className="table-item-thumb"
                      />
                    ) : (
                      <span className="table-item-thumb-placeholder">🧋</span>
                    )}
                  </td>
                  <td>
                    <strong>{item.name}</strong>
                  </td>
                  <td>{item.categoryName || item.categoryId}</td>
                  <td>{formatCurrency(item.price)}</td>
                  <td>
                    <span
                      className={`badge ${
                        item.isAvailable !== false ? "badge-success" : "badge-danger"
                      }`}
                    >
                      {item.isAvailable !== false ? "Đang bán" : "Tạm hết"}
                    </span>
                  </td>
                  <td className="actions-cell">
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => navigate(`/admin/menu-items/${item.id}/edit`)}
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
        title="Xác nhận xóa món"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa món "${deleteTarget.name}" khỏi thực đơn?`
            : ""
        }
        confirmText="Xóa món"
        loading={deleting}
        onConfirm={handleConfirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
