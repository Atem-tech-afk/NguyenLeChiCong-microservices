import { Outlet } from "react-router-dom";
import Header from "../components/Header";
import Footer from "../components/Footer";

/**
 * Layout giao diện dành cho khách hàng gồm Header, vùng nội dung chính và Footer.
 */
export default function ClientLayout() {
  return (
    <div>
      <Header />
      <main className="client-main">
        <div className="container">
          <Outlet />
        </div>
      </main>
      <Footer />
    </div>
  );
}
