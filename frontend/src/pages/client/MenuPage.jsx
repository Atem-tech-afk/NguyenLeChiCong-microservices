import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { orderService } from "../../services/orderService";
import { extractApiError } from "../../utils/format";
import MenuItemCard from "../../components/MenuItemCard";
import Cart from "../../components/Cart";

/**
 * Trang thực đơn khách hàng: tìm kiếm, lọc theo danh mục, thêm món vào giỏ và đặt hàng.
 */
export default function MenuPage() {
  const navigate = useNavigate();
  const [categories, setCategories] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState("ALL");
  const [searchTerm, setSearchTerm] = useState("");
  const [cartItems, setCartItems] = useState([]);
  const [customerName, setCustomerName] = useState("");
  const [customerPhone, setCustomerPhone] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [loadError, setLoadError] = useState("");
  const [orderError, setOrderError] = useState("");

  useEffect(() => {
    async function fetchMenuData() {
      try {
        setLoading(true);
        setLoadError("");
        const [cats, items] = await Promise.all([
          categoryService.getAll(),
          menuItemService.getAll(),
        ]);
        setCategories(cats);
        setMenuItems(items);
      } catch (err) {
        setLoadError(
          extractApiError(
            err,
            "Không thể tải thực đơn. Vui lòng kiểm tra Menu Service (port 8081)."
          )
        );
      } finally {
        setLoading(false);
      }
    }
    fetchMenuData();
  }, []);

  const handleAddToCart = (item, quantity) => {
    setOrderError("");
    setCartItems((prev) => {
      const existing = prev.find((c) => c.id === item.id);
      if (existing) {
        return prev.map((c) =>
          c.id === item.id ? { ...c, quantity: c.quantity + quantity } : c
        );
      }
      return [...prev, { ...item, quantity }];
    });
  };

  const handleUpdateQuantity = (itemId, newQty) => {
    if (newQty <= 0) {
      setCartItems((prev) => prev.filter((c) => c.id !== itemId));
      return;
    }
    setCartItems((prev) =>
      prev.map((c) => (c.id === itemId ? { ...c, quantity: newQty } : c))
    );
  };

  const handleRemoveItem = (itemId) => {
    setCartItems((prev) => prev.filter((c) => c.id !== itemId));
  };

  const handleSubmitOrder = async () => {
    setOrderError("");
    if (!customerName.trim()) {
      setOrderError("Vui lòng nhập tên khách hàng!");
      return;
    }
    if (cartItems.length === 0) {
      setOrderError("Vui lòng chọn ít nhất một món!");
      return;
    }

    const orderPayload = {
      customerName: customerName.trim(),
      customerPhone: customerPhone.trim(),
      items: cartItems.map((item) => ({
        menuItemId: item.id,
        quantity: Number(item.quantity),
      })),
    };

    try {
      setSubmitting(true);
      const createdOrder = await orderService.create(orderPayload);
      setCartItems([]);
      navigate("/order-success", { state: { order: createdOrder } });
    } catch (err) {
      setOrderError(
        extractApiError(
          err,
          "Không thể đặt hàng! Kiểm tra Order Service (8082) và Menu Service (8081)."
        )
      );
    } finally {
      setSubmitting(false);
    }
  };

  const filteredItems = menuItems.filter((item) => {
    const matchCategory =
      selectedCategory === "ALL" ||
      String(item.categoryId) === String(selectedCategory);
    const matchSearch = item.name
      .toLowerCase()
      .includes(searchTerm.trim().toLowerCase());
    return matchCategory && matchSearch;
  });

  return (
    <div>
      <div className="page-header">
        <h1>Thực đơn &amp; Đặt món</h1>
      </div>

      {loadError && <div className="alert alert-error">{loadError}</div>}

      <div className="menu-layout">
        <div>
          <div className="filter-bar">
            <button
              type="button"
              className={`chip ${selectedCategory === "ALL" ? "active" : ""}`}
              onClick={() => setSelectedCategory("ALL")}
            >
              Tất cả
            </button>
            {categories.map((cat) => (
              <button
                key={cat.id}
                type="button"
                className={`chip ${
                  String(selectedCategory) === String(cat.id) ? "active" : ""
                }`}
                onClick={() => setSelectedCategory(cat.id)}
              >
                {cat.name}
              </button>
            ))}
            <input
              type="text"
              className="search-input"
              placeholder="Tìm tên món..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </div>

          {loading ? (
            <div className="card">Đang tải danh sách món...</div>
          ) : filteredItems.length === 0 ? (
            <div className="card">Không tìm thấy món phù hợp.</div>
          ) : (
            <div className="product-grid">
              {filteredItems.map((item) => (
                <MenuItemCard
                  key={item.id}
                  item={item}
                  onAddToCart={handleAddToCart}
                />
              ))}
            </div>
          )}
        </div>

        <Cart
          items={cartItems}
          customerName={customerName}
          customerPhone={customerPhone}
          onCustomerNameChange={setCustomerName}
          onCustomerPhoneChange={setCustomerPhone}
          onUpdateQuantity={handleUpdateQuantity}
          onRemoveItem={handleRemoveItem}
          onSubmitOrder={handleSubmitOrder}
          submitting={submitting}
          errorMessage={orderError}
        />
      </div>
    </div>
  );
}
