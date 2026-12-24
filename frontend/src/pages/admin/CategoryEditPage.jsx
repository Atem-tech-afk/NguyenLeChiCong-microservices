import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { extractApiError } from "../../utils/format";

/**
 * Trang thêm mới hoặc chỉnh sửa thông tin danh mục món trong trang quản trị.
 */
export default function CategoryEditPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();

  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [loading, setLoading] = useState(isEdit);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isEdit) return;
    async function loadCategory() {
      try {
        setLoading(true);
        setError("");
        const data = await categoryService.getById(id);
        setName(data.name || "");
        setDescription(data.description || "");
      } catch (err) {
        setError(extractApiError(err, "Không thể tải thông tin danh mục."));
      } finally {
        setLoading(false);
      }
    }
    loadCategory();
  }, [id, isEdit]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    const payload = {
      name: name.trim(),
      description: description.trim(),
    };
    try {
      setSubmitting(true);
      if (isEdit) {
        await categoryService.update(id, payload);
        navigate("/admin/categories", {
          state: { success: `Cập nhật danh mục #${id} thành công!` },
        });
      } else {
        await categoryService.create(payload);
        navigate("/admin/categories", {
          state: { success: "Thêm danh mục mới thành công!" },
        });
      }
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu danh mục."));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ maxWidth: "760px", margin: "0 auto" }}>
      <div className="page-header">
        <div>
          <h1 style={{ fontSize: "1.45rem" }}>
            {isEdit ? `Chỉnh sửa Danh mục #${id}` : "Thêm danh mục mới"}
          </h1>
          <p style={{ color: "var(--text-muted)", fontSize: "0.88rem", marginTop: "2px" }}>
            {isEdit
              ? "Cập nhật tên và mô tả cho danh mục thực đơn."
              : "Tạo nhóm danh mục mới để phân loại các món trong thực đơn."}
          </p>
        </div>
        <Link to="/admin/categories" className="btn btn-outline">
          ← Quay lại danh sách
        </Link>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card" style={{ padding: 0, overflow: "hidden" }}>
        <div
          style={{
            padding: "14px 22px",
            borderBottom: "1px solid var(--border)",
            background: "#f8fafc",
            fontWeight: 600,
            fontSize: "0.95rem",
          }}
        >
          Thông tin danh mục
        </div>

        {loading ? (
          <div style={{ padding: "24px 22px", color: "var(--text-muted)" }}>
            Đang tải thông tin danh mục...
          </div>
        ) : (
          <form onSubmit={handleSubmit}>
            <div style={{ padding: "20px 22px" }}>
              <div className="form-group">
                <label htmlFor="catName">Tên danh mục *</label>
                <input
                  id="catName"
                  type="text"
                  className="form-control"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="VD: Trà sữa, Cà phê truyền thống..."
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: 0 }}>
                <label htmlFor="catDesc">Mô tả</label>
                <textarea
                  id="catDesc"
                  rows={3}
                  className="form-control"
                  style={{ resize: "vertical" }}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Nhập mô tả ngắn cho danh mục..."
                />
              </div>
            </div>

            <div
              style={{
                padding: "14px 22px",
                borderTop: "1px solid var(--border)",
                background: "#f8fafc",
                display: "flex",
                justifyContent: "flex-end",
                gap: "10px",
              }}
            >
              <Link to="/admin/categories" className="btn btn-outline">
                Hủy
              </Link>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? "Đang lưu..." : isEdit ? "Lưu cập nhật" : "Thêm danh mục"}
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
}
