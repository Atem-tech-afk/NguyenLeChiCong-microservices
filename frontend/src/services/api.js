import axios from "axios";

export const menuApi = axios.create({
  baseURL: import.meta.env.VITE_MENU_API_URL || "http://localhost:8081/api",
  timeout: 10000,
});

export const orderApi = axios.create({
  baseURL: import.meta.env.VITE_ORDER_API_URL || "http://localhost:8082/api",
  timeout: 10000,
});
