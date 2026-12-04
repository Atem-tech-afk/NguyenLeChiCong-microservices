import { NavLink } from "react-router-dom";

export default function Header() {
  return (
    <header className="site-header">
      <div className="container header-inner">
        <NavLink to="/" className="brand">
          <span>☕</span>
          <span>Cafe &amp; Tea Microservices</span>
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
        </nav>
      </div>
    </header>
  );
}
