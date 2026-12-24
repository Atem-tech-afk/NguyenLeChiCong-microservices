import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { MOCK_USERS, loginMock, setCurrentUser } from "../../services/authService";

/**
 * Trang đăng nhập giả lập (Mock Auth) cho phép đăng nhập hoặc chuyển nhanh theo vai trò.
 */
export default function LoginPage() {
  const navigate = useNavigate();
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("123456");
  const [error, setError] = useState("");

  const redirectByRole = (user) => {
    if (user.role === "CUSTOMER") {
      navigate("/menu");
    } else {
      navigate("/admin");
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    setError("");
    const res = loginMock(username, password);
    if (!res.ok) {
      setError(res.message);
      return;
    }
    redirectByRole(res.user);
  };

  const handleQuickLogin = (user) => {
    setCurrentUser(user);
    redirectByRole(user);
  };

  return (
    <div
      style={{
        maxWidth: "420px",
        margin: "40px auto",
        padding: "28px",
        borderRadius: "12px",
        background: "var(--surface, #fff)",
        border: "1px solid var(--border, #e2e8f0)",
        boxShadow: "0 4px 16px rgba(0, 0, 0, 0.06)",
      }}
    >
      <h2 style={{ marginBottom: "6px", textAlign: "center" }}>
        ☕ Đăng nhập (Mock Auth)
      </h2>
      <p
        style={{
          marginBottom: "20px",
          textAlign: "center",
          fontSize: "0.88rem",
          color: "var(--muted, #64748b)",
        }}
      >
        Tài khoản giả lập phục vụ kiểm thử Lab 05
      </p>

      {error && (
        <div className="alert alert-error" style={{ marginBottom: "14px" }}>
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="login-username">Tên đăng nhập</label>
          <input
            id="login-username"
            type="text"
            className="form-control"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            placeholder="admin / cashier / barista / customer"
          />
        </div>

        <div className="form-group">
          <label htmlFor="login-password">Mật khẩu</label>
          <input
            id="login-password"
            type="password"
            className="form-control"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Nhập mật khẩu bất kỳ (vd: 123456)"
          />
        </div>

        <button
          type="submit"
          className="btn btn-primary"
          style={{ width: "100%", padding: "10px", marginTop: "4px" }}
        >
          Đăng nhập
        </button>
      </form>

      <div
        style={{
          marginTop: "22px",
          paddingTop: "16px",
          borderTop: "1px solid var(--border, #e2e8f0)",
        }}
      >
        <div
          style={{
            fontSize: "0.82rem",
            color: "var(--muted, #64748b)",
            marginBottom: "10px",
            textAlign: "center",
          }}
        >
          Hoặc chọn nhanh tài khoản mẫu:
        </div>
        <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "8px" }}>
          {MOCK_USERS.map((u) => (
            <button
              key={u.username}
              type="button"
              className="btn btn-outline"
              onClick={() => handleQuickLogin(u)}
              style={{ fontSize: "0.8rem", padding: "7px 8px" }}
            >
              {u.role} ({u.username})
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}
