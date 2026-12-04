import { useEffect, useState } from "react";
import { categoryService } from "../../services/categoryService";
import { extractApiError } from "../../utils/format";

export default function CategoryManagementPage() {
  const [categories, setCategories] = useState([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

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

  const resetForm = () => {
    setName("");
    setDescription("");
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      setSubmitting(true);
      const payload = { name: name.trim(), description: description.trim() };
      if (editingId) {
        await categoryService.update(editingId, payload);
        setSuccess("Cập nhật danh mục thành công!");
      } else {
        await categoryService.create(payload);
        setSuccess("Thêm danh mục thành công!");
      }
      resetForm();
      await fetchCategories();
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu danh mục."));
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (cat) => {
    setEditingId(cat.id);
    setName(cat.name || "");
    setDescription(cat.description || "");
    setError("");
    setSuccess("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Bạn có chắc muốn xóa danh mục này?")) return;
    setError("");
    setSuccess("");
    try {
      await categoryService.remove(id);
      setSuccess("Đã xóa danh mục!");
      await fetchCategories();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa danh mục."));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Danh mục</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: "24px" }}>
        <h3 style={{ marginBottom: "14px" }}>
          {editingId ? `Cập nhật danh mục #${editingId}` : "Thêm danh mục mới"}
        </h3>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="catName">Tên danh mục *</label>
            <input
              id="catName"
              type="text"
              className="form-control"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="VD: Trà sữa, Cà phê..."
            />
          </div>
          <div className="form-group">
            <label htmlFor="catDesc">Mô tả</label>
            <input
              id="catDesc"
              type="text"
              className="form-control"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Mô tả ngắn..."
            />
          </div>
          <div style={{ display: "flex", gap: "10px" }}>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? "Đang lưu..." : editingId ? "Lưu cập nhật" : "Thêm mới"}
            </button>
            {editingId && (
              <button type="button" className="btn btn-outline" onClick={resetForm}>
                Hủy
              </button>
            )}
          </div>
        </form>
      </div>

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
                      onClick={() => handleEdit(cat)}
                    >
                      Sửa
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => handleDelete(cat.id)}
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
    </div>
  );
}
