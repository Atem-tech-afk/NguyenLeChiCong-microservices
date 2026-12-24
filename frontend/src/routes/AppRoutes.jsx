import { Navigate, Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import MenuPage from "../pages/client/MenuPage";
import OrderSuccessPage from "../pages/client/OrderSuccessPage";
import LoginPage from "../pages/client/LoginPage";
import DashboardPage from "../pages/admin/DashboardPage";
import CategoryManagementPage from "../pages/admin/CategoryManagementPage";
import CategoryEditPage from "../pages/admin/CategoryEditPage";
import MenuItemManagementPage from "../pages/admin/MenuItemManagementPage";
import MenuItemEditPage from "../pages/admin/MenuItemEditPage";
import OrderManagementPage from "../pages/admin/OrderManagementPage";
import PreparationManagementPage from "../pages/admin/PreparationManagementPage";
import PaymentManagementPage from "../pages/admin/PaymentManagementPage";
import InventoryManagementPage from "../pages/admin/InventoryManagementPage";
import CustomerManagementPage from "../pages/admin/CustomerManagementPage";
import EmployeeManagementPage from "../pages/admin/EmployeeManagementPage";

/**
 * Cấu hình định tuyến toàn ứng dụng cho giao diện khách hàng và trang quản trị Admin.
 */
export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<ClientLayout />}>
        <Route index element={<HomePage />} />
        <Route path="menu" element={<MenuPage />} />
        <Route path="order-success" element={<OrderSuccessPage />} />
        <Route path="login" element={<LoginPage />} />
      </Route>

      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="categories" element={<CategoryManagementPage />} />
        <Route path="categories/new" element={<CategoryEditPage />} />
        <Route path="categories/:id/edit" element={<CategoryEditPage />} />
        <Route path="menu-items" element={<MenuItemManagementPage />} />
        <Route path="menu-items/new" element={<MenuItemEditPage />} />
        <Route path="menu-items/:id/edit" element={<MenuItemEditPage />} />
        <Route path="orders" element={<OrderManagementPage />} />
        <Route path="preparations" element={<PreparationManagementPage />} />
        <Route path="payments" element={<PaymentManagementPage />} />
        <Route path="inventory" element={<InventoryManagementPage />} />
        <Route path="customers" element={<CustomerManagementPage />} />
        <Route path="employees" element={<EmployeeManagementPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
