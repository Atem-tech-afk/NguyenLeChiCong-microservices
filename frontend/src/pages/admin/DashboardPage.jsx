import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { orderService } from "../../services/orderService";
import {
  extractApiError,
  formatCurrency,
  formatOrderStatus,
  getOrderStatusBadgeClass,
} from "../../utils/format";

/**
 * Trang tổng quan quản trị hiển thị thống kê danh mục, thực đơn, đơn hàng, doanh thu và đơn gần nhất.
 */
export default function DashboardPage() {
  const [stats, setStats] = useState({
    categories: 0,
    menuItems: 0,
    orders: 0,
    revenue: 0,
  });
  const [recentOrders, setRecentOrders] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadDashboard() {
      try {
        setLoading(true);
        const [cats, items, orders] = await Promise.all([
          categoryService.getAll(),
          menuItemService.getAll(),
          orderService.getAll(),
        ]);
        const revenue = orders.reduce(
          (sum, o) => sum + Number(o.totalAmount || 0),
          0
        );
        setStats({
          categories: cats.length,
          menuItems: items.length,
          orders: orders.length,
          revenue,
        });
        setRecentOrders(orders.slice(0, 5));
      } catch (err) {
        setError(
          extractApiError(err, "Không thể tải dữ liệu tổng quan từ Backend.")
        );
      } finally {
        setLoading(false);
      }
    }
    loadDashboard();
  }, []);

  return (
    <div>
      <div className="page-header">
        <h1>Tổng quan hệ thống (Dashboard)</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="stats-grid">
        <div className="card stat-card">
          <h3>Danh mục món</h3>
          <div className="stat-value">{loading ? "..." : stats.categories}</div>
          <Link to="/admin/categories" style={{ fontSize: "0.85rem", color: "var(--primary)" }}>
            Quản lý danh mục →
          </Link>
        </div>
        <div className="card stat-card">
          <h3>Món trong thực đơn</h3>
          <div className="stat-value">{loading ? "..." : stats.menuItems}</div>
          <Link to="/admin/menu-items" style={{ fontSize: "0.85rem", color: "var(--primary)" }}>
            Quản lý thực đơn →
          </Link>
        </div>
        <div className="card stat-card">
          <h3>Tổng đơn hàng</h3>
          <div className="stat-value">{loading ? "..." : stats.orders}</div>
          <Link to="/admin/orders" style={{ fontSize: "0.85rem", color: "var(--primary)" }}>
            Quản lý đơn hàng →
          </Link>
        </div>
        <div className="card stat-card">
          <h3>Tổng doanh thu</h3>
          <div className="stat-value" style={{ color: "var(--success)" }}>
            {loading ? "..." : formatCurrency(stats.revenue)}
          </div>
        </div>
      </div>

      <div className="card">
        <h3 style={{ marginBottom: "14px" }}>Đơn hàng gần đây</h3>
        {recentOrders.length === 0 ? (
          <p style={{ color: "var(--text-muted)" }}>Chưa có đơn hàng nào.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã đơn</th>
                  <th>Khách hàng</th>
                  <th>Trạng thái</th>
                  <th>Tổng tiền</th>
                </tr>
              </thead>
              <tbody>
                {recentOrders.map((o) => (
                  <tr key={o.id}>
                    <td>{o.orderCode}</td>
                    <td>{o.customerName}</td>
                    <td>
                      <span className={`badge ${getOrderStatusBadgeClass(o.status)}`}>
                        {formatOrderStatus(o.status)}
                      </span>
                    </td>
                    <td>{formatCurrency(o.totalAmount)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
