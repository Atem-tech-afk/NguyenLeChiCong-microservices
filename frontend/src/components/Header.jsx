import { NavLink } from "react-router-dom";
import { getCurrentUser } from "../services/authService";

/**
 * Component thanh đầu trang khách hàng kèm liên kết điều hướng và thông tin tài khoản giả lập hiện tại.
 */
export default function Header() {
  const currentUser = getCurrentUser();

  return (
    <header className="site-header">
      <div className="container header-inner">
        <NavLink to="/" className="brand">
          <span className="brand-icon">☕</span>
          <span className="brand-text">
            <strong>An Nhiên</strong>
            <small>Coffee &amp; Tea</small>
          </span>
        </NavLink>
        <nav className="nav-links">
          <NavLink
            to="/"
            end
            className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
          >
            Trang chủ
          </NavLink>
          <NavLink
            to="/menu"
            className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
          >
            Đặt món
          </NavLink>
          <NavLink to="/admin" className="nav-link nav-link-admin">
            Quản trị (Admin)
          </NavLink>
          <NavLink
            to="/login"
            className="header-user-pill"
            title={`Tài khoản giả lập: ${currentUser.fullName} (${currentUser.roleLabel}) — Bấm để đổi tài khoản`}
          >
            <span
              className="user-avatar"
              style={{ width: "26px", height: "26px", fontSize: "0.75rem" }}
            >
              {currentUser.fullName?.charAt(0) || "U"}
            </span>
            <span style={{ fontWeight: 600 }}>{currentUser.username}</span>
            <span
              className="badge badge-info"
              style={{ fontSize: "0.68rem", padding: "1px 6px" }}
            >
              {currentUser.role}
            </span>
          </NavLink>
        </nav>
      </div>
    </header>
  );
}
