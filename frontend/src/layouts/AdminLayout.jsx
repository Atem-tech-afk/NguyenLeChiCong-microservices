import { NavLink, Outlet } from "react-router-dom";

export default function AdminLayout() {
  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">☕ Admin Panel</div>
        <NavLink
          to="/admin"
          end
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Dashboard
        </NavLink>
        <NavLink
          to="/admin/categories"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Quản lý Danh mục
        </NavLink>
        <NavLink
          to="/admin/menu-items"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Quản lý Thực đơn
        </NavLink>
        <NavLink
          to="/admin/orders"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Quản lý Đơn hàng
        </NavLink>
        <div style={{ marginTop: "auto", paddingTop: "16px", borderTop: "1px solid #1e293b" }}>
          <NavLink to="/" className="admin-nav-link">
            ← Về trang Client
          </NavLink>
        </div>
      </aside>

      <main className="admin-content">
        <Outlet />
      </main>
    </div>
  );
}
