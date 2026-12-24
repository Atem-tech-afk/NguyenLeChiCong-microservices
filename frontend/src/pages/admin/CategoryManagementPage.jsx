import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import ConfirmModal from "../../components/ConfirmModal";
import { categoryService } from "../../services/categoryService";
import { extractApiError } from "../../utils/format";

/**
 * Trang quản lý danh mục món (xem danh sách, thêm mới, sửa và xóa danh mục).
 */
export default function CategoryManagementPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [deleting, setDeleting] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(location.state?.success || "");

  const fetchCategories = async () => {
    try {
      setLoading(true);
      setError("");
      const data = await categoryService.getAll();
      setCategories(data);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách danh mục."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCategories();
  }, []);

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      await categoryService.remove(deleteTarget.id);
      setSuccess(`Đã xóa danh mục "${deleteTarget.name}"!`);
      setDeleteTarget(null);
      await fetchCategories();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa danh mục."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Danh mục</h1>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => navigate("/admin/categories/new")}
        >
          + Thêm danh mục mới
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Tên danh mục</th>
              <th>Mô tả</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan="4">Đang tải dữ liệu...</td>
              </tr>
            ) : categories.length === 0 ? (
              <tr>
                <td colSpan="4">Chưa có danh mục nào.</td>
              </tr>
            ) : (
              categories.map((cat) => (
                <tr key={cat.id}>
                  <td>{cat.id}</td>
                  <td>
                    <strong>{cat.name}</strong>
                  </td>
                  <td>{cat.description || "-"}</td>
                  <td className="actions-cell">
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => navigate(`/admin/categories/${cat.id}/edit`)}
                    >
                      Sửa
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => setDeleteTarget(cat)}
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

      <ConfirmModal
        isOpen={Boolean(deleteTarget)}
        title="Xác nhận xóa danh mục"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa danh mục "${deleteTarget.name}"? Hành động này không thể hoàn tác.`
            : ""
        }
        confirmText="Xóa danh mục"
        loading={deleting}
        onConfirm={handleConfirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
