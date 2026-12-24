import { useState } from "react";
import { NavLink, Outlet } from "react-router-dom";
import {
  MOCK_USERS,
  getCurrentUser,
  switchMockRole,
} from "../services/authService";

/**
 * Layout khung giao diện quản trị gồm thanh điều hướng bên trái, bộ chuyển vai trò giả lập và vùng nội dung.
 */
export default function AdminLayout() {
  const [currentUser, setCurrentUserState] = useState(() => getCurrentUser());

  const handleRoleChange = (e) => {
    const updated = switchMockRole(e.target.value);
    setCurrentUserState(updated);
  };

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">☕ An Nhiên Admin</div>
        <div className="admin-user-card">
          <div className="admin-user-header">
            <span className="user-avatar">
              {currentUser.fullName?.charAt(0) || "A"}
            </span>
            <div style={{ minWidth: 0 }}>
              <div
                style={{
                  fontWeight: 600,
                  fontSize: "0.86rem",
                  whiteSpace: "nowrap",
                  overflow: "hidden",
                  textOverflow: "ellipsis",
                }}
                title={currentUser.fullName}
              >
                {currentUser.fullName}
              </div>
              <div style={{ display: "flex", alignItems: "center", gap: "6px", marginTop: "2px" }}>
                <span className="badge badge-info" style={{ fontSize: "0.7rem", padding: "1px 7px" }}>
                  {currentUser.role}
                </span>
              </div>
            </div>
          </div>
          <label
            htmlFor="mock-role-select"
            style={{
              display: "block",
              fontSize: "0.74rem",
              color: "var(--text-muted)",
              marginBottom: "4px",
              fontWeight: 500,
            }}
          >
            Vai trò giả lập (Mock Auth)
          </label>
          <select
            id="mock-role-select"
            className="form-control"
            value={currentUser.role}
            onChange={handleRoleChange}
            style={{ padding: "6px 8px", fontSize: "0.82rem" }}
          >
            {MOCK_USERS.map((u) => (
              <option key={u.role} value={u.role}>
                {u.role} — {u.roleLabel}
              </option>
            ))}
          </select>
        </div>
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
        <NavLink
          to="/admin/preparations"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Pha chế (Barista)
        </NavLink>
        <NavLink
          to="/admin/payments"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Thanh toán & Chốt ca
        </NavLink>
        <NavLink
          to="/admin/inventory"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Kho nguyên liệu
        </NavLink>
        <NavLink
          to="/admin/customers"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Khách hàng
        </NavLink>
        <NavLink
          to="/admin/employees"
          className={({ isActive }) =>
            `admin-nav-link ${isActive ? "active" : ""}`
          }
        >
          Nhân viên & Ca làm
        </NavLink>
        <div className="admin-sidebar-footer">
          <NavLink
            to="/login"
            className={({ isActive }) =>
              `admin-nav-link ${isActive ? "active" : ""}`
            }
          >
            🔑 Đổi tài khoản / Đăng nhập
          </NavLink>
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
