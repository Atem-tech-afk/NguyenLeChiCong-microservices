import { formatCurrency } from "../utils/format";

/**
 * Component hiển thị giỏ hàng, điều chỉnh số lượng món, nhập thông tin khách và gửi đơn đặt hàng.
 */
export default function Cart({
  items,
  customerName,
  customerPhone,
  onCustomerNameChange,
  onCustomerPhoneChange,
  onUpdateQuantity,
  onRemoveItem,
  onSubmitOrder,
  submitting,
  errorMessage,
}) {
  const totalAmount = items.reduce(
    (sum, item) => sum + Number(item.price) * Number(item.quantity),
    0
  );

  return (
    <div className="card cart-panel">
      <h3>🛒 Giỏ hàng ({items.length})</h3>

      {errorMessage && <div className="alert alert-error">{errorMessage}</div>}

      {items.length === 0 ? (
        <p style={{ color: "var(--text-muted)", margin: "16px 0" }}>
          Chưa có món nào được chọn. Hãy chọn món từ thực đơn bên trái.
        </p>
      ) : (
        <div className="cart-items">
          {items.map((item) => (
            <div key={item.id} className="cart-item">
              <div>
                <strong>{item.name}</strong>
                <div style={{ fontSize: "0.85rem", color: "var(--text-muted)" }}>
                  {formatCurrency(item.price)} x {item.quantity} ={" "}
                  <strong>{formatCurrency(item.price * item.quantity)}</strong>
                </div>
                <div className="cart-controls">
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
                  >
                    -
                  </button>
                  <span>{item.quantity}</span>
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
                  >
                    +
                  </button>
                </div>
              </div>
              <button
                type="button"
                className="btn btn-danger btn-sm"
                style={{ alignSelf: "flex-start" }}
                onClick={() => onRemoveItem(item.id)}
              >
                Xóa
              </button>
            </div>
          ))}
        </div>
      )}

      <div className="cart-total">
        <span>Tổng tiền dự kiến:</span>
        <span style={{ color: "var(--danger)" }}>
          {formatCurrency(totalAmount)}
        </span>
      </div>

      <div className="form-group">
        <label htmlFor="customerName">Tên khách hàng *</label>
        <input
          id="customerName"
          type="text"
          className="form-control"
          placeholder="Nhập họ tên khách hàng..."
          value={customerName}
          onChange={(e) => onCustomerNameChange(e.target.value)}
        />
      </div>

      <div className="form-group">
        <label htmlFor="customerPhone">Số điện thoại</label>
        <input
          id="customerPhone"
          type="text"
          className="form-control"
          placeholder="VD: 0901234567"
          value={customerPhone}
          onChange={(e) => onCustomerPhoneChange(e.target.value)}
        />
      </div>

      <button
        type="button"
        className="btn btn-success"
        style={{ width: "100%" }}
        onClick={onSubmitOrder}
        disabled={submitting || items.length === 0}
      >
        {submitting ? "Đang xử lý đặt hàng..." : "Đặt hàng ngay"}
      </button>
    </div>
  );
}
