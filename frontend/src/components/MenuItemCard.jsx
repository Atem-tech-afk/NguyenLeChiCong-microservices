import { useState } from "react";
import { formatCurrency } from "../utils/format";

/**
 * Component thẻ món trong thực đơn, cho phép chọn số lượng và thêm vào giỏ hàng.
 */
export default function MenuItemCard({ item, onAddToCart }) {
  const [quantity, setQuantity] = useState(1);

  const handleAdd = () => {
    const qty = Math.max(1, Number(quantity) || 1);
    onAddToCart(item, qty);
    setQuantity(1);
  };

  const available = item.isAvailable !== false;

  return (
    <div className="product-card">
      <div className="product-thumb">
        {item.imageUrl ? (
          <img src={item.imageUrl} alt={item.name} />
        ) : (
          <span>🧋</span>
        )}
      </div>
      <div className="product-body">
        <span className="product-category">
          {item.categoryName || "Thực đơn"}
        </span>
        <div className="product-title">{item.name}</div>
        <p className="product-desc">
          {item.description || "Thức uống pha chế tươi ngon mỗi ngày."}
        </p>
        <div className="product-price">{formatCurrency(item.price)}</div>

        <div className="product-qty-row">
          <input
            type="number"
            min="1"
            value={quantity}
            onChange={(e) => setQuantity(e.target.value)}
            className="qty-input"
            disabled={!available}
          />
          <button
            type="button"
            className="btn btn-primary btn-sm"
            style={{ flex: 1 }}
            onClick={handleAdd}
            disabled={!available}
          >
            {available ? "+ Thêm vào giỏ" : "Tạm hết"}
          </button>
        </div>
      </div>
    </div>
  );
}
