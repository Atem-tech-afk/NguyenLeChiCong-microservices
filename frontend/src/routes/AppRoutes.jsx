import { Navigate, Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import MenuPage from "../pages/client/MenuPage";
import OrderSuccessPage from "../pages/client/OrderSuccessPage";
import DashboardPage from "../pages/admin/DashboardPage";
import CategoryManagementPage from "../pages/admin/CategoryManagementPage";
import MenuItemManagementPage from "../pages/admin/MenuItemManagementPage";
import OrderManagementPage from "../pages/admin/OrderManagementPage";

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<ClientLayout />}>
        <Route index element={<HomePage />} />
        <Route path="menu" element={<MenuPage />} />
        <Route path="order-success" element={<OrderSuccessPage />} />
      </Route>

      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="categories" element={<CategoryManagementPage />} />
        <Route path="menu-items" element={<MenuItemManagementPage />} />
        <Route path="orders" element={<OrderManagementPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
