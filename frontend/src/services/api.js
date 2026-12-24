/**
 * Khởi tạo các Axios instance kết nối tới từng microservice backend.
 */
import axios from "axios";

/** Client gọi API của menu-service. */
export const menuApi = axios.create({
  baseURL: import.meta.env.VITE_MENU_API_URL || "http://localhost:8081/api",
  timeout: 10000,
});

/** Client gọi API của order-service. */
export const orderApi = axios.create({
  baseURL: import.meta.env.VITE_ORDER_API_URL || "http://localhost:8082/api",
  timeout: 10000,
});

/** Client gọi API của customer-service. */
export const customerApi = axios.create({
  baseURL: import.meta.env.VITE_CUSTOMER_API_URL || "http://localhost:8083/api",
  timeout: 10000,
});

/** Client gọi API của inventory-service. */
export const inventoryApi = axios.create({
  baseURL: import.meta.env.VITE_INVENTORY_API_URL || "http://localhost:8084/api",
  timeout: 10000,
});

/** Client gọi API của preparation-service. */
export const preparationApi = axios.create({
  baseURL: import.meta.env.VITE_PREPARATION_API_URL || "http://localhost:8085/api",
  timeout: 10000,
});

/** Client gọi API của payment-service. */
export const paymentApi = axios.create({
  baseURL: import.meta.env.VITE_PAYMENT_API_URL || "http://localhost:8086/api",
  timeout: 10000,
});

/** Client gọi API của employee-service. */
export const employeeApi = axios.create({
  baseURL: import.meta.env.VITE_EMPLOYEE_API_URL || "http://localhost:8087/api",
  timeout: 10000,
});
