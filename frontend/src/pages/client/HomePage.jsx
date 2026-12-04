import { Link } from "react-router-dom";

export default function HomePage() {
  return (
    <div>
      <section className="hero-card">
        <h1>Chào mừng đến với Hệ thống Quán Cafe &amp; Trà sữa</h1>
        <p>
          Ứng dụng minh họa kiến trúc Microservices (Menu Service &amp; Order
          Service) giao tiếp đồng bộ qua RestClient và tích hợp giao diện ReactJS.
        </p>
        <div style={{ display: "flex", gap: "12px", flexWrap: "wrap" }}>
          <Link to="/menu" className="btn btn-success">
            Xem thực đơn &amp; Đặt món
          </Link>
          <Link
            to="/admin"
            className="btn btn-outline"
            style={{ background: "rgba(255,255,255,0.12)", color: "#fff" }}
          >
            Vào trang Quản trị (Admin)
          </Link>
        </div>
      </section>

      <section className="feature-grid">
        <div className="card">
          <h3>☕ Menu Service (8081)</h3>
          <p style={{ color: "var(--text-muted)", marginTop: "8px" }}>
            Quản lý danh mục (Categories) và thực đơn (Menu Items) với DTO,
            Jakarta Validation và Exception Handling.
          </p>
        </div>
        <div className="card">
          <h3>🧾 Order Service (8082)</h3>
          <p style={{ color: "var(--text-muted)", marginTop: "8px" }}>
            Tiếp nhận đơn hàng, gọi Menu Service qua RestClient để lấy giá thực
            tế, tính tổng tiền và lưu đơn hàng.
          </p>
        </div>
        <div className="card">
          <h3>⚛️ ReactJS Client &amp; Admin</h3>
          <p style={{ color: "var(--text-muted)", marginTop: "8px" }}>
            Giao diện khách hàng đặt món trực tiếp và giao diện quản trị CRUD
            đầy đủ cho Danh mục, Món và Đơn hàng.
          </p>
        </div>
      </section>
    </div>
  );
}
