import { Link } from "react-router-dom";

/**
 * Trang chủ giới thiệu An Nhiên Coffee & Tea và điều hướng tới thực đơn hoặc trang quản trị.
 */
export default function HomePage() {
  return (
    <div>
      <section className="hero-card">
        <h1>An Nhiên Coffee &amp; Tea</h1>
        <p>
          Hệ thống đặt món và quản lý bán hàng tại quầy. Chọn món nhanh chóng,
          tính tiền tự động và theo dõi đơn hàng theo thời gian thực.
        </p>
        <div style={{ display: "flex", gap: "10px", flexWrap: "wrap", marginTop: "4px" }}>
          <Link to="/menu" className="btn btn-primary">
            Mở thực đơn &amp; Đặt món
          </Link>
          <Link to="/admin" className="btn btn-outline">
            Vào trang Quản trị (POS)
          </Link>
        </div>
      </section>

      <section className="feature-grid">
        <div className="card feature-card">
          <h3>☕ Cà Phê &amp; Đồ Uống</h3>
          <p style={{ color: "var(--text-muted)", marginTop: "6px", fontSize: "0.92rem" }}>
            Đầy đủ các món cà phê truyền thống, trà trái cây, trà sữa và bánh
            ngọt kèm theo.
          </p>
        </div>
        <div className="card feature-card">
          <h3>🧾 Tạo Đơn Nhanh</h3>
          <p style={{ color: "var(--text-muted)", marginTop: "6px", fontSize: "0.92rem" }}>
            Thêm món vào giỏ hàng, điều chỉnh số lượng và xác nhận đơn chỉ trong
            vài giây.
          </p>
        </div>
        <div className="card feature-card">
          <h3>📊 Quản Lý Tập Trung</h3>
          <p style={{ color: "var(--text-muted)", marginTop: "6px", fontSize: "0.92rem" }}>
            Theo dõi doanh thu, cập nhật thực đơn, tải ảnh món và xử lý trạng
            thái đơn hàng dễ dàng.
          </p>
        </div>
      </section>
    </div>
  );
}
