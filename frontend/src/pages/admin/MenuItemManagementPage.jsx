import { useEffect, useState } from "react";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { extractApiError, formatCurrency } from "../../utils/format";

const EMPTY_FORM = {
  name: "",
  price: "",
  description: "",
  imageUrl: "",
  isAvailable: true,
  categoryId: "",
};

export default function MenuItemManagementPage() {
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const fetchData = async () => {
    try {
      setLoading(true);
      setError("");
      const [itemList, catList] = await Promise.all([
        menuItemService.getAll(),
        categoryService.getAll(),
      ]);
      setItems(itemList);
      setCategories(catList);
      if (!editingId && catList.length > 0 && !form.categoryId) {
        setForm((prev) => ({ ...prev, categoryId: String(catList[0].id) }));
      }
    } catch (err) {
      setError(extractApiError(err, "Không thể tải dữ liệu thực đơn."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const resetForm = () => {
    setEditingId(null);
    setForm({
      ...EMPTY_FORM,
      categoryId: categories.length > 0 ? String(categories[0].id) : "",
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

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
      if (editingId) {
        await menuItemService.update(editingId, payload);
        setSuccess("Cập nhật món thành công!");
      } else {
        await menuItemService.create(payload);
        setSuccess("Thêm món mới thành công!");
      }
      resetForm();
      await fetchData();
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu thông tin món."));
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (item) => {
    setEditingId(item.id);
    setForm({
      name: item.name || "",
      price: item.price ?? "",
      description: item.description || "",
      imageUrl: item.imageUrl || "",
      isAvailable: item.isAvailable !== false,
      categoryId: item.categoryId ? String(item.categoryId) : "",
    });
    setError("");
    setSuccess("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Bạn có chắc muốn xóa món này?")) return;
    setError("");
    setSuccess("");
    try {
      await menuItemService.remove(id);
      setSuccess("Đã xóa món khỏi thực đơn!");
      await fetchData();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa món."));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Thực đơn (Menu Items)</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: "24px" }}>
        <h3 style={{ marginBottom: "14px" }}>
          {editingId ? `Cập nhật món #${editingId}` : "Thêm món mới"}
        </h3>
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
              />
            </div>

            <div className="form-group">
              <label htmlFor="itemCategory">Danh mục *</label>
              <select
                id="itemCategory"
                className="form-control"
                value={form.categoryId}
                onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
              >
                <option value="">-- Chọn danh mục --</option>
                {categories.map((cat) => (
                  <option key={cat.id} value={cat.id}>
                    {cat.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="itemImage">URL Hình ảnh</label>
              <input
                id="itemImage"
                type="text"
                className="form-control"
                value={form.imageUrl}
                onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
                placeholder="https://..."
              />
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

          <div style={{ marginBottom: "14px", display: "flex", alignItems: "center", gap: "8px" }}>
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
              {submitting ? "Đang lưu..." : editingId ? "Lưu cập nhật" : "Thêm món"}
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
                <td colSpan="6">Đang tải dữ liệu...</td>
              </tr>
            ) : items.length === 0 ? (
              <tr>
                <td colSpan="6">Chưa có món nào.</td>
              </tr>
            ) : (
              items.map((item) => (
                <tr key={item.id}>
                  <td>{item.id}</td>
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
                      onClick={() => handleEdit(item)}
                    >
                      Sửa
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => handleDelete(item.id)}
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
