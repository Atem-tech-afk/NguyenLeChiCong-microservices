import { useEffect, useState } from "react";
import { paymentService } from "../../services/paymentService";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/format";

const INITIAL_PAY_FORM = {
  orderId: "",
  orderCode: "",
  amount: "",
  paymentMethod: "CASH",
  status: "COMPLETED",
  transactionReference: "",
  cashierId: "1",
};

const INITIAL_SHIFT_FORM = {
  cashierId: "1",
  cashierName: "",
  totalOrders: "0",
  totalCash: "0",
  totalBanking: "0",
  totalAmount: "0",
  closingNote: "",
};

/**
 * Trang quản lý giao dịch thanh toán, hoàn tiền và lịch sử chốt ca thu ngân.
 */
export default function PaymentManagementPage() {
  const [tab, setTab] = useState("payments"); // "payments" | "shifts"
  const [payments, setPayments] = useState([]);
  const [shifts, setShifts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [showPayForm, setShowPayForm] = useState(false);
  const [payForm, setPayForm] = useState(INITIAL_PAY_FORM);
  const [showShiftForm, setShowShiftForm] = useState(false);
  const [shiftForm, setShiftForm] = useState(INITIAL_SHIFT_FORM);

  const fetchData = async () => {
    try {
      setLoading(true);
      setError("");
      const [payData, shiftData] = await Promise.all([
        paymentService.getAllPayments(),
        paymentService.getShiftHistory(),
      ]);
      setPayments(payData);
      setShifts(shiftData);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải dữ liệu thanh toán."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handlePaySubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      const created = await paymentService.pay({
        orderId: Number(payForm.orderId),
        orderCode: payForm.orderCode,
        amount: Number(payForm.amount),
        paymentMethod: payForm.paymentMethod,
        status: payForm.status,
        transactionReference: payForm.transactionReference || null,
        cashierId: payForm.cashierId ? Number(payForm.cashierId) : 1,
      });
      setPayments((prev) => [created, ...prev]);
      setSuccess(`Đã ghi nhận thanh toán cho đơn #${created.orderCode}`);
      setPayForm(INITIAL_PAY_FORM);
      setShowPayForm(false);
    } catch (err) {
      setError(extractApiError(err, "Không thể xử lý thanh toán."));
    }
  };

  const handleRefund = async (payment) => {
    setError("");
    setSuccess("");
    try {
      const updated = await paymentService.refund(payment.id, "Hoàn tiền từ Admin");
      setPayments((prev) => prev.map((p) => (p.id === payment.id ? updated : p)));
      setSuccess(`Đã hoàn tiền giao dịch #${payment.id}`);
    } catch (err) {
      setError(extractApiError(err, "Không thể hoàn tiền giao dịch."));
    }
  };

  const handleShiftSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      const cash = Number(shiftForm.totalCash || 0);
      const banking = Number(shiftForm.totalBanking || 0);
      const total = Number(shiftForm.totalAmount || cash + banking);
      const saved = await paymentService.closeShift({
        cashierId: Number(shiftForm.cashierId || 1),
        cashierName: shiftForm.cashierName,
        totalOrders: Number(shiftForm.totalOrders || 0),
        totalCash: cash,
        totalBanking: banking,
        totalAmount: total,
        closingNote: shiftForm.closingNote,
      });
      setShifts((prev) => [saved, ...prev]);
      setSuccess("Đã chốt ca thành công!");
      setShiftForm(INITIAL_SHIFT_FORM);
      setShowShiftForm(false);
    } catch (err) {
      setError(extractApiError(err, "Không thể chốt ca."));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Thanh toán & Chốt ca</h1>
        <div style={{ display: "flex", gap: "8px" }}>
          <button
            type="button"
            className={`btn ${tab === "payments" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setTab("payments")}
          >
            Giao dịch thanh toán
          </button>
          <button
            type="button"
            className={`btn ${tab === "shifts" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setTab("shifts")}
          >
            Lịch sử chốt ca
          </button>
          <button type="button" className="btn btn-outline" onClick={fetchData}>
            Làm mới
          </button>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {tab === "payments" ? (
        <>
          <div style={{ marginBottom: "16px" }}>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setShowPayForm((v) => !v)}
            >
              {showPayForm ? "Đóng form thanh toán" : "+ Tạo thanh toán mới"}
            </button>
          </div>

          {showPayForm && (
            <form
              onSubmit={handlePaySubmit}
              className="card"
              style={{ padding: "16px", marginBottom: "20px" }}
            >
              <h3 style={{ marginTop: 0 }}>Ghi nhận thanh toán</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px" }}>
                <div>
                  <label>Order ID *</label>
                  <input
                    type="number"
                    className="form-control"
                    required
                    value={payForm.orderId}
                    onChange={(e) => setPayForm({ ...payForm, orderId: e.target.value })}
                  />
                </div>
                <div>
                  <label>Mã đơn *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={payForm.orderCode}
                    onChange={(e) => setPayForm({ ...payForm, orderCode: e.target.value })}
                  />
                </div>
                <div>
                  <label>Số tiền *</label>
                  <input
                    type="number"
                    className="form-control"
                    required
                    min="0"
                    value={payForm.amount}
                    onChange={(e) => setPayForm({ ...payForm, amount: e.target.value })}
                  />
                </div>
                <div>
                  <label>Phương thức</label>
                  <select
                    className="form-control"
                    value={payForm.paymentMethod}
                    onChange={(e) => setPayForm({ ...payForm, paymentMethod: e.target.value })}
                  >
                    <option value="CASH">Tiền mặt (CASH)</option>
                    <option value="BANKING">Chuyển khoản (BANKING)</option>
                    <option value="MOMO">Ví MoMo</option>
                    <option value="CARD">Thẻ (CARD)</option>
                  </select>
                </div>
                <div>
                  <label>Mã tham chiếu</label>
                  <input
                    type="text"
                    className="form-control"
                    value={payForm.transactionReference}
                    onChange={(e) => setPayForm({ ...payForm, transactionReference: e.target.value })}
                  />
                </div>
              </div>
              <div style={{ marginTop: "12px" }}>
                <button type="submit" className="btn btn-primary">
                  Xác nhận thanh toán
                </button>
              </div>
            </form>
          )}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Mã giao dịch</th>
                  <th>Đơn hàng</th>
                  <th>Số tiền</th>
                  <th>Phương thức</th>
                  <th>Trạng thái</th>
                  <th>Thời gian</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="8">Đang tải giao dịch...</td>
                  </tr>
                ) : payments.length === 0 ? (
                  <tr>
                    <td colSpan="8">Chưa có giao dịch thanh toán nào.</td>
                  </tr>
                ) : (
                  payments.map((p) => (
                    <tr key={p.id}>
                      <td>{p.id}</td>
                      <td>{p.paymentCode || p.transactionReference || "-"}</td>
                      <td>
                        <strong>{p.orderCode || `#${p.orderId}`}</strong>
                      </td>
                      <td>
                        <strong>{formatCurrency(p.amount)}</strong>
                      </td>
                      <td>{p.paymentMethod}</td>
                      <td>
                        <span
                          className={`badge ${
                            p.status === "COMPLETED" || p.status === "PAID"
                              ? "badge-success"
                              : p.status === "REFUNDED"
                              ? "badge-danger"
                              : "badge-warning"
                          }`}
                        >
                          {p.status}
                        </span>
                      </td>
                      <td>{formatDateTime(p.paidAt || p.createdAt)}</td>
                      <td>
                        {p.status !== "REFUNDED" && (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => handleRefund(p)}
                          >
                            Hoàn tiền
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </>
      ) : (
        <>
          <div style={{ marginBottom: "16px" }}>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setShowShiftForm((v) => !v)}
            >
              {showShiftForm ? "Đóng form chốt ca" : "+ Chốt ca mới"}
            </button>
          </div>

          {showShiftForm && (
            <form
              onSubmit={handleShiftSubmit}
              className="card"
              style={{ padding: "16px", marginBottom: "20px" }}
            >
              <h3 style={{ marginTop: 0 }}>Biên bản chốt ca</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px" }}>
                <div>
                  <label>ID Thu ngân *</label>
                  <input
                    type="number"
                    className="form-control"
                    required
                    value={shiftForm.cashierId}
                    onChange={(e) => setShiftForm({ ...shiftForm, cashierId: e.target.value })}
                  />
                </div>
                <div>
                  <label>Tên thu ngân *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={shiftForm.cashierName}
                    onChange={(e) => setShiftForm({ ...shiftForm, cashierName: e.target.value })}
                  />
                </div>
                <div>
                  <label>Tổng số đơn</label>
                  <input
                    type="number"
                    className="form-control"
                    value={shiftForm.totalOrders}
                    onChange={(e) => setShiftForm({ ...shiftForm, totalOrders: e.target.value })}
                  />
                </div>
                <div>
                  <label>Tiền mặt</label>
                  <input
                    type="number"
                    className="form-control"
                    value={shiftForm.totalCash}
                    onChange={(e) => setShiftForm({ ...shiftForm, totalCash: e.target.value })}
                  />
                </div>
                <div>
                  <label>Chuyển khoản</label>
                  <input
                    type="number"
                    className="form-control"
                    value={shiftForm.totalBanking}
                    onChange={(e) => setShiftForm({ ...shiftForm, totalBanking: e.target.value })}
                  />
                </div>
                <div>
                  <label>Ghi chú</label>
                  <input
                    type="text"
                    className="form-control"
                    value={shiftForm.closingNote}
                    onChange={(e) => setShiftForm({ ...shiftForm, closingNote: e.target.value })}
                  />
                </div>
              </div>
              <div style={{ marginTop: "12px" }}>
                <button type="submit" className="btn btn-primary">
                  Lưu chốt ca
                </button>
              </div>
            </form>
          )}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Ngày ca</th>
                  <th>Thu ngân</th>
                  <th>Số đơn</th>
                  <th>Tiền mặt</th>
                  <th>Chuyển khoản</th>
                  <th>Tổng cộng</th>
                  <th>Ghi chú</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="8">Đang tải lịch sử chốt ca...</td>
                  </tr>
                ) : shifts.length === 0 ? (
                  <tr>
                    <td colSpan="8">Chưa có lịch sử chốt ca.</td>
                  </tr>
                ) : (
                  shifts.map((s) => (
                    <tr key={s.id}>
                      <td>{s.id}</td>
                      <td>{s.shiftDate}</td>
                      <td>{s.cashierName || `#${s.cashierId}`}</td>
                      <td>{s.totalOrders}</td>
                      <td>{formatCurrency(s.totalCash)}</td>
                      <td>{formatCurrency(s.totalBanking)}</td>
                      <td>
                        <strong>{formatCurrency(s.totalAmount)}</strong>
                      </td>
                      <td>{s.closingNote || "-"}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}
