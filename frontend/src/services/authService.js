/**
 * Service giả lập xác thực và phân quyền người dùng (Mock Auth) lưu trên localStorage.
 */
const AUTH_STORAGE_KEY = "annhien_mock_user";

/** Danh sách tài khoản giả lập theo các vai trò ADMIN, CASHIER, BARISTA, CUSTOMER. */
export const MOCK_USERS = [
  {
    id: 1,
    name: "Nguyễn Lê Chí Công",
    fullName: "Nguyễn Lê Chí Công",
    username: "admin",
    role: "ADMIN",
    roleLabel: "Quản trị viên",
  },
  {
    id: 2,
    name: "Lê Minh Thư",
    fullName: "Lê Minh Thư",
    username: "cashier",
    role: "CASHIER",
    roleLabel: "Thu ngân",
  },
  {
    id: 3,
    name: "Trần Hữu Phước",
    fullName: "Trần Hữu Phước",
    username: "barista",
    role: "BARISTA",
    roleLabel: "Pha chế (Barista)",
  },
  {
    id: 4,
    name: "Khách hàng mẫu",
    fullName: "Khách hàng mẫu",
    username: "customer",
    role: "CUSTOMER",
    roleLabel: "Khách hàng",
  },
];

/** Tài khoản giả lập mặc định (Admin). */
export const mockUser = MOCK_USERS[0];

/** Lấy thông tin người dùng giả lập hiện tại từ localStorage. */
export function getCurrentUser() {
  try {
    const saved = localStorage.getItem(AUTH_STORAGE_KEY);
    if (saved) {
      const parsed = JSON.parse(saved);
      if (parsed && parsed.role) {
        return parsed;
      }
    }
  } catch {
    // Fallback to default mockUser if localStorage is unavailable or invalid
  }
  return mockUser;
}

/** Lưu thông tin người dùng giả lập hiện tại vào localStorage. */
export function setCurrentUser(user) {
  try {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(user));
  } catch {
    // Ignore storage errors in restricted environments
  }
  return user;
}

/** Chuyển đổi nhanh vai trò người dùng giả lập theo mã role. */
export function switchMockRole(role) {
  const found = MOCK_USERS.find((u) => u.role === role) || mockUser;
  return setCurrentUser(found);
}

/** Kiểm tra người dùng hiện tại có thuộc một trong các vai trò được chỉ định không. */
export function hasRole(...roles) {
  const user = getCurrentUser();
  return roles.includes(user.role);
}

/** Kiểm tra người dùng hiện tại có phải là ADMIN không. */
export function isAdmin() {
  return hasRole("ADMIN");
}

/** Xử lý đăng nhập giả lập theo tên đăng nhập và mật khẩu. */
export function loginMock(username, password) {
  const cleanUser = (username || "").trim().toLowerCase();
  if (!cleanUser) {
    return { ok: false, message: "Vui lòng nhập tên đăng nhập." };
  }
  if (!password || !password.trim()) {
    return { ok: false, message: "Vui lòng nhập mật khẩu." };
  }
  const found = MOCK_USERS.find((u) => u.username.toLowerCase() === cleanUser);
  if (!found) {
    return {
      ok: false,
      message: "Tài khoản không tồn tại (thử: admin, cashier, barista, customer).",
    };
  }
  setCurrentUser(found);
  return { ok: true, user: found };
}

/** Đăng xuất tài khoản giả lập khỏi localStorage và trả về tài khoản mặc định. */
export function logoutMock() {
  try {
    localStorage.removeItem(AUTH_STORAGE_KEY);
  } catch {
    // Ignore storage errors
  }
  return mockUser;
}
