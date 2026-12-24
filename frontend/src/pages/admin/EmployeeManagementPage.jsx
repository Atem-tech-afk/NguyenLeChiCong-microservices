import { useEffect, useState } from "react";
import ConfirmModal from "../../components/ConfirmModal";
import { employeeService } from "../../services/employeeService";
import { extractApiError, formatCurrency } from "../../utils/format";

const EMPTY_EMP = {
  employeeCode: "",
  fullName: "",
  phoneNumber: "",
  email: "",
  role: "BARISTA",
  status: "ACTIVE",
  hourlySalary: "30000",
  joinedDate: "",
};

const EMPTY_SHIFT = {
  employeeId: "",
  employeeName: "",
  shiftDate: new Date().toISOString().slice(0, 10),
  shiftType: "MORNING",
  status: "SCHEDULED",
  note: "",
};

/**
 * Trang quản lý nhân viên và lịch phân ca làm việc trong trang quản trị.
 */
export default function EmployeeManagementPage() {
  const [tab, setTab] = useState("employees"); // "employees" | "shifts"
  const [employees, setEmployees] = useState([]);
  const [shifts, setShifts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [showEmpForm, setShowEmpForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [empForm, setEmpForm] = useState(EMPTY_EMP);

  const [showShiftForm, setShowShiftForm] = useState(false);
  const [shiftForm, setShiftForm] = useState(EMPTY_SHIFT);

  const [deleteTarget, setDeleteTarget] = useState(null); // { type: "emp" | "shift", item }
  const [deleting, setDeleting] = useState(false);

  const fetchData = async () => {
    try {
      setLoading(true);
      setError("");
      const [empData, shiftData] = await Promise.all([
        employeeService.getAll(),
        employeeService.getAllShifts(),
      ]);
      setEmployees(empData || []);
      setShifts(shiftData || []);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải dữ liệu nhân viên."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleSaveEmployee = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    const payload = {
      employeeCode: empForm.employeeCode,
      fullName: empForm.fullName,
      phoneNumber: empForm.phoneNumber,
      email: empForm.email || null,
      role: empForm.role,
      status: empForm.status,
      hourlySalary: Number(empForm.hourlySalary || 0),
      joinedDate: empForm.joinedDate || null,
    };
    try {
      if (editingId) {
        await employeeService.update(editingId, payload);
        setSuccess(`Đã cập nhật nhân viên "${payload.fullName}"`);
      } else {
        await employeeService.create(payload);
        setSuccess(`Đã thêm nhân viên "${payload.fullName}"`);
      }
      setShowEmpForm(false);
      setEditingId(null);
      setEmpForm(EMPTY_EMP);
      fetchData();
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu nhân viên."));
    }
  };

  const handleSaveShift = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    const selectedEmp = employees.find((emp) => String(emp.id) === String(shiftForm.employeeId));
    try {
      await employeeService.scheduleShift({
        employeeId: Number(shiftForm.employeeId),
        employeeName: selectedEmp ? selectedEmp.fullName : shiftForm.employeeName,
        shiftDate: shiftForm.shiftDate,
        shiftType: shiftForm.shiftType,
        status: shiftForm.status,
        note: shiftForm.note,
      });
      setSuccess("Đã xếp ca làm việc thành công!");
      setShowShiftForm(false);
      setShiftForm(EMPTY_SHIFT);
      fetchData();
    } catch (err) {
      setError(extractApiError(err, "Không thể xếp ca làm việc."));
    }
  };

  const handleShiftStatusChange = async (shiftId, status) => {
    setError("");
    setSuccess("");
    try {
      const updated = await employeeService.updateShiftStatus(shiftId, status);
      setShifts((prev) => prev.map((s) => (s.id === shiftId ? updated : s)));
      setSuccess("Đã cập nhật trạng thái ca làm!");
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái ca."));
    }
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setError("");
    setSuccess("");
    try {
      setDeleting(true);
      if (deleteTarget.type === "emp") {
        await employeeService.remove(deleteTarget.item.id);
        setSuccess(`Đã xóa nhân viên "${deleteTarget.item.fullName}"`);
      } else {
        await employeeService.removeShift(deleteTarget.item.id);
        setSuccess("Đã xóa ca làm việc!");
      }
      setDeleteTarget(null);
      fetchData();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa dữ liệu."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Nhân viên & Ca làm</h1>
        <div style={{ display: "flex", gap: "8px" }}>
          <button
            type="button"
            className={`btn ${tab === "employees" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setTab("employees")}
          >
            Danh sách Nhân viên
          </button>
          <button
            type="button"
            className={`btn ${tab === "shifts" ? "btn-primary" : "btn-outline"}`}
            onClick={() => setTab("shifts")}
          >
            Lịch Ca làm việc
          </button>
          <button type="button" className="btn btn-outline" onClick={fetchData}>
            Làm mới
          </button>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {tab === "employees" ? (
        <>
          <div style={{ marginBottom: "16px" }}>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => {
                setEditingId(null);
                setEmpForm(EMPTY_EMP);
                setShowEmpForm((v) => !v);
              }}
            >
              {showEmpForm ? "Đóng form" : "+ Thêm nhân viên"}
            </button>
          </div>

          {showEmpForm && (
            <form onSubmit={handleSaveEmployee} className="card" style={{ padding: "16px", marginBottom: "20px" }}>
              <h3 style={{ marginTop: 0 }}>{editingId ? "Cập nhật nhân viên" : "Thêm nhân viên mới"}</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px" }}>
                <div>
                  <label>Mã NV *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={empForm.employeeCode}
                    onChange={(e) => setEmpForm({ ...empForm, employeeCode: e.target.value })}
                  />
                </div>
                <div>
                  <label>Họ tên *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={empForm.fullName}
                    onChange={(e) => setEmpForm({ ...empForm, fullName: e.target.value })}
                  />
                </div>
                <div>
                  <label>SĐT *</label>
                  <input
                    type="text"
                    className="form-control"
                    required
                    value={empForm.phoneNumber}
                    onChange={(e) => setEmpForm({ ...empForm, phoneNumber: e.target.value })}
                  />
                </div>
                <div>
                  <label>Email</label>
                  <input
                    type="email"
                    className="form-control"
                    value={empForm.email}
                    onChange={(e) => setEmpForm({ ...empForm, email: e.target.value })}
                  />
                </div>
                <div>
                  <label>Vai trò</label>
                  <select
                    className="form-control"
                    value={empForm.role}
                    onChange={(e) => setEmpForm({ ...empForm, role: e.target.value })}
                  >
                    <option value="MANAGER">MANAGER</option>
                    <option value="CASHIER">CASHIER</option>
                    <option value="BARISTA">BARISTA</option>
                    <option value="STAFF">STAFF</option>
                  </select>
                </div>
                <div>
                  <label>Lương/giờ</label>
                  <input
                    type="number"
                    className="form-control"
                    value={empForm.hourlySalary}
                    onChange={(e) => setEmpForm({ ...empForm, hourlySalary: e.target.value })}
                  />
                </div>
              </div>
              <div style={{ marginTop: "12px", display: "flex", gap: "8px" }}>
                <button type="submit" className="btn btn-primary">
                  Lưu
                </button>
                <button type="button" className="btn btn-outline" onClick={() => setShowEmpForm(false)}>
                  Hủy
                </button>
              </div>
            </form>
          )}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Mã NV</th>
                  <th>Họ tên</th>
                  <th>SĐT</th>
                  <th>Vai trò</th>
                  <th>Lương/giờ</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="8">Đang tải danh sách nhân viên...</td>
                  </tr>
                ) : employees.length === 0 ? (
                  <tr>
                    <td colSpan="8">Chưa có nhân viên nào.</td>
                  </tr>
                ) : (
                  employees.map((emp) => (
                    <tr key={emp.id}>
                      <td>{emp.id}</td>
                      <td>
                        <strong>{emp.employeeCode}</strong>
                      </td>
                      <td>{emp.fullName}</td>
                      <td>{emp.phoneNumber}</td>
                      <td>
                        <span className="badge badge-info">{emp.role}</span>
                      </td>
                      <td>{formatCurrency(emp.hourlySalary)}</td>
                      <td>
                        <span
                          className={`badge ${
                            emp.status === "ACTIVE" ? "badge-success" : "badge-danger"
                          }`}
                        >
                          {emp.status}
                        </span>
                      </td>
                      <td className="actions-cell">
                        <button
                          type="button"
                          className="btn btn-outline btn-sm"
                          onClick={() => {
                            setEditingId(emp.id);
                            setEmpForm({
                              employeeCode: emp.employeeCode,
                              fullName: emp.fullName,
                              phoneNumber: emp.phoneNumber,
                              email: emp.email || "",
                              role: emp.role,
                              status: emp.status,
                              hourlySalary: emp.hourlySalary,
                              joinedDate: emp.joinedDate || "",
                            });
                            setShowEmpForm(true);
                          }}
                        >
                          Sửa
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => setDeleteTarget({ type: "emp", item: emp })}
                        >
                          Xóa
                        </button>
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
              {showShiftForm ? "Đóng form" : "+ Xếp ca làm việc"}
            </button>
          </div>

          {showShiftForm && (
            <form onSubmit={handleSaveShift} className="card" style={{ padding: "16px", marginBottom: "20px" }}>
              <h3 style={{ marginTop: 0 }}>Xếp ca làm việc</h3>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px" }}>
                <div>
                  <label>Nhân viên *</label>
                  <select
                    className="form-control"
                    required
                    value={shiftForm.employeeId}
                    onChange={(e) => setShiftForm({ ...shiftForm, employeeId: e.target.value })}
                  >
                    <option value="">-- Chọn nhân viên --</option>
                    {employees.map((emp) => (
                      <option key={emp.id} value={emp.id}>
                        {emp.fullName} ({emp.role})
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label>Ngày làm *</label>
                  <input
                    type="date"
                    className="form-control"
                    required
                    value={shiftForm.shiftDate}
                    onChange={(e) => setShiftForm({ ...shiftForm, shiftDate: e.target.value })}
                  />
                </div>
                <div>
                  <label>Ca làm</label>
                  <select
                    className="form-control"
                    value={shiftForm.shiftType}
                    onChange={(e) => setShiftForm({ ...shiftForm, shiftType: e.target.value })}
                  >
                    <option value="MORNING">Sáng (MORNING)</option>
                    <option value="AFTERNOON">Chiều (AFTERNOON)</option>
                    <option value="EVENING">Tối (EVENING)</option>
                  </select>
                </div>
                <div>
                  <label>Ghi chú</label>
                  <input
                    type="text"
                    className="form-control"
                    value={shiftForm.note}
                    onChange={(e) => setShiftForm({ ...shiftForm, note: e.target.value })}
                  />
                </div>
              </div>
              <div style={{ marginTop: "12px" }}>
                <button type="submit" className="btn btn-primary">
                  Lưu ca làm
                </button>
              </div>
            </form>
          )}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nhân viên</th>
                  <th>Ngày</th>
                  <th>Ca làm</th>
                  <th>Trạng thái</th>
                  <th>Ghi chú</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="7">Đang tải lịch ca làm...</td>
                  </tr>
                ) : shifts.length === 0 ? (
                  <tr>
                    <td colSpan="7">Chưa có lịch ca làm việc nào.</td>
                  </tr>
                ) : (
                  shifts.map((s) => (
                    <tr key={s.id}>
                      <td>{s.id}</td>
                      <td>
                        <strong>{s.employeeName || `#${s.employeeId}`}</strong>
                      </td>
                      <td>{s.shiftDate}</td>
                      <td>{s.shiftType}</td>
                      <td>
                        <select
                          className="form-control"
                          style={{ padding: "4px 8px", minWidth: "140px" }}
                          value={s.status}
                          onChange={(e) => handleShiftStatusChange(s.id, e.target.value)}
                        >
                          <option value="SCHEDULED">SCHEDULED</option>
                          <option value="PRESENT">PRESENT</option>
                          <option value="ABSENT">ABSENT</option>
                        </select>
                      </td>
                      <td>{s.note || "-"}</td>
                      <td>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => setDeleteTarget({ type: "shift", item: s })}
                        >
                          Xóa
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </>
      )}

      <ConfirmModal
        isOpen={Boolean(deleteTarget)}
        title="Xác nhận xóa"
        message={
          deleteTarget
            ? deleteTarget.type === "emp"
              ? `Bạn có chắc muốn xóa nhân viên "${deleteTarget.item.fullName}"?`
              : "Bạn có chắc muốn xóa ca làm việc này?"
            : ""
        }
        confirmText="Xóa"
        loading={deleting}
        onConfirm={handleConfirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
