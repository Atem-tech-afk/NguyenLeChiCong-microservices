import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { extractApiError } from "../../utils/format";

/**
 * Trang thêm mới hoặc chỉnh sửa món trong thực đơn kèm upload ảnh món.
 */
export default function MenuItemEditPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();

  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({
    name: "",
    price: "",
    description: "",
    imageUrl: "",
    isAvailable: true,
    categoryId: "",
  });
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [uploadingImage, setUploadingImage] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        setError("");
        const catList = await categoryService.getAll();
        setCategories(catList);

        if (isEdit) {
          const item = await menuItemService.getById(id);
          setForm({
            name: item.name || "",
            price: item.price ?? "",
            description: item.description || "",
            imageUrl: item.imageUrl || "",
            isAvailable: item.isAvailable !== false,
            categoryId: item.categoryId ? String(item.categoryId) : "",
          });
        } else if (catList.length > 0) {
          setForm((prev) => ({ ...prev, categoryId: String(catList[0].id) }));
        }
      } catch (err) {
        setError(extractApiError(err, "Không thể tải dữ liệu món."));
      } finally {
        setLoading(false);
      }
    }
    loadData();
  }, [id, isEdit]);

  const handleImageFileChange = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setError("");
    try {
      setUploadingImage(true);
      const data = await menuItemService.uploadImage(file);
      setForm((prev) => ({ ...prev, imageUrl: data.url || "" }));
    } catch (err) {
      setError(extractApiError(err, "Không thể tải ảnh lên. Vui lòng thử lại."));
    } finally {
      setUploadingImage(false);
      e.target.value = "";
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    const payload = {
      name: form.name.trim(),
      price: form.price === "" ? null : Number(form.price),
      description: form.description.trim(),
      imageUrl: form.imageUrl.trim(),
      isAvailable: Boolean(form.isAvailable),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
    };

    try {
      setSubmitting(true);
      if (isEdit) {
        await menuItemService.update(id, payload);
        navigate("/admin/menu-items", {
          state: { success: `Cập nhật món #${id} thành công!` },
        });
      } else {
        await menuItemService.create(payload);
        navigate("/admin/menu-items", {
          state: { success: "Thêm món mới thành công!" },
        });
      }
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu thông tin món."));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>{isEdit ? `Chỉnh sửa Món #${id}` : "Thêm món mới"}</h1>
        <Link to="/admin/menu-items" className="btn btn-outline">
          ← Quay lại danh sách
        </Link>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        {loading ? (
          <p>Đang tải dữ liệu...</p>
        ) : (
          <form onSubmit={handleSubmit}>
            <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: "12px" }}>
              <div className="form-group">
                <label htmlFor="itemName">Tên món *</label>
                <input
                  id="itemName"
                  type="text"
                  className="form-control"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="VD: Trà sữa trân châu"
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="itemPrice">Giá (VNĐ) *</label>
                <input
                  id="itemPrice"
                  type="number"
                  className="form-control"
                  value={form.price}
                  onChange={(e) => setForm({ ...form, price: e.target.value })}
                  placeholder="VD: 35000"
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="itemCategory">Danh mục *</label>
                <select
                  id="itemCategory"
                  className="form-control"
                  value={form.categoryId}
                  onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
                  required
                >
                  <option value="">-- Chọn danh mục --</option>
                  {categories.map((cat) => (
                    <option key={cat.id} value={cat.id}>
                      {cat.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="itemDesc">Mô tả</label>
              <input
                id="itemDesc"
                type="text"
                className="form-control"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                placeholder="Mô tả món..."
              />
            </div>

            <div className="form-group">
              <label htmlFor="itemImageFile">Hình ảnh món</label>
              <div className="image-upload-box">
                {form.imageUrl ? (
                  <img
                    src={form.imageUrl}
                    alt="Xem trước"
                    className="image-preview-thumb"
                  />
                ) : (
                  <div className="image-preview-placeholder">🧋</div>
                )}
                <div style={{ flex: 1, minWidth: "220px", display: "flex", flexDirection: "column", gap: "8px" }}>
                  <div style={{ display: "flex", gap: "8px", alignItems: "center", flexWrap: "wrap" }}>
                    <label
                      htmlFor="itemImageFile"
                      className="btn btn-outline btn-sm"
                      style={{ margin: 0, cursor: uploadingImage ? "not-allowed" : "pointer" }}
                    >
                      {uploadingImage ? "Đang tải ảnh..." : "📁 Chọn file ảnh"}
                    </label>
                    <input
                      id="itemImageFile"
                      type="file"
                      accept="image/*"
                      onChange={handleImageFileChange}
                      disabled={uploadingImage}
                      style={{ display: "none" }}
                    />
                    {form.imageUrl && (
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        onClick={() => setForm((prev) => ({ ...prev, imageUrl: "" }))}
                      >
                        Xóa ảnh
                      </button>
                    )}
                  </div>
                  <input
                    id="itemImage"
                    type="text"
                    className="form-control"
                    value={form.imageUrl}
                    onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
                    placeholder="Hoặc dán URL ảnh (https://...)"
                  />
                </div>
              </div>
            </div>

            <div style={{ marginBottom: "16px", display: "flex", alignItems: "center", gap: "8px" }}>
              <input
                id="itemAvailable"
                type="checkbox"
                checked={form.isAvailable}
                onChange={(e) => setForm({ ...form, isAvailable: e.target.checked })}
              />
              <label htmlFor="itemAvailable">Đang mở bán (Available)</label>
            </div>

            <div style={{ display: "flex", gap: "10px" }}>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? "Đang lưu..." : isEdit ? "Lưu cập nhật" : "Thêm món"}
              </button>
              <Link to="/admin/menu-items" className="btn btn-outline">
                Hủy
              </Link>
            </div>
          </form>
        )}
      </div>
    </div>
  );
}
