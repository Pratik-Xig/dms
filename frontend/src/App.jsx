import { useEffect, useMemo, useState } from "react";
import { api } from "./api";

/* ───── role menus ───── */
const roleMenus = {
  ADMIN: [
    { key: "dashboard", label: "Dashboard", path: "/admin/reports" },
    { key: "dealers", label: "Dealers", path: "/admin/dealers" },
    { key: "employees", label: "Employees", path: "/admin/employees" },
    { key: "leads", label: "Leads", path: "/admin/leads" },
    { key: "config", label: "Settings", path: "/admin/config" },
    { key: "logs", label: "Activity Logs", path: "/admin/activity-logs" },
  ],
  DEALER: [
    { key: "employees", label: "Employees", path: "/dealer/employees" },
    { key: "leads", label: "Leads", path: "/dealer/leads" },
    { key: "vehicles", label: "Vehicles", path: "/dealer/vehicles" },
    { key: "discounts", label: "Discounts", path: "/dealer/discounts" },
  ],
  EMPLOYEE: [
    { key: "stats", label: "My Stats", path: "/employee/my-stats" },
    { key: "leads", label: "My Leads", path: "/employee/my-leads" },
    { key: "customers", label: "Customers", path: "/employee/my-customers" },
    {
      key: "testdrives",
      label: "Test Drives",
      path: "/employee/my-test-drives",
    },
    { key: "bookings", label: "Bookings", path: "/employee/my-bookings" },
    { key: "quotations", label: "Quotations", path: "/employee/quotations" },
    { key: "insurance", label: "Insurance", path: "/employee/insurance" },
    { key: "inventory", label: "Inventory", path: "/employee/inventory" },
    { key: "discounts", label: "Discounts", path: "/employee/discounts" },
    { key: "exchanges", label: "Exchanges", path: "/employee/exchanges" },
    { key: "enquiries", label: "Enquiries", path: "/employee/enquiries" },
  ],
};

/* ───── Login ───── */
function Login({ onLogin }) {
  const [email, setEmail] = useState("employee@dms.local");
  const [password, setPassword] = useState("Employee@123");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await api("/auth/login", "POST", { email, password });
      onLogin(res);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-wrap">
      <form className="panel login-panel" onSubmit={submit}>
        <div className="login-header">
          <h1>DMS</h1>
          <p>Dealer Management System</p>
        </div>
        <label>Email</label>
        <input
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="Enter email"
        />
        <label>Password</label>
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="Enter password"
        />
        {error && <div className="error">{error}</div>}
        <button disabled={loading}>
          {loading ? "Signing in..." : "Sign In"}
        </button>
      </form>
    </div>
  );
}

/* ───── Generic data table ───── */
function DataTable({ data }) {
  if (!Array.isArray(data))
    return <pre className="json-block">{JSON.stringify(data, null, 2)}</pre>;
  if (data.length === 0) return <div className="empty">No records found</div>;
  const headers = Object.keys(data[0]);
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            {headers.map((h) => (
              <th key={h}>{h}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {data.map((row, idx) => (
            <tr key={idx}>
              {headers.map((h) => (
                <td key={h}>{String(row[h] ?? "")}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

/* ───── Dashboard cards ───── */
function DashboardCards({ report }) {
  const entries = Object.entries(report || {});
  return (
    <div className="cards">
      {entries.map(([k, v]) => (
        <div className="card" key={k}>
          <div className="card-key">{k.replace(/([A-Z])/g, " $1").trim()}</div>
          <div className="card-val">{String(v)}</div>
        </div>
      ))}
    </div>
  );
}

/* ═══════════════════════════════════════
   EMPLOYEE: Customer Panel
   ═══════════════════════════════════════ */
const emptyCustomer = { name: "", phone: "", email: "", address: "" };

function EmployeeCustomerPanel({ customers, token, reload }) {
  const [form, setForm] = useState(emptyCustomer);
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const onChange = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSaving(true);
    try {
      if (editingId) {
        await api(`/employee/customers/${editingId}`, "PUT", form, token);
      } else {
        await api("/employee/customers", "POST", form, token);
      }
      setForm(emptyCustomer);
      setEditingId(null);
      await reload();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const onEdit = (c) => {
    setEditingId(c.id);
    setForm({
      name: c.name || "",
      phone: c.phone || "",
      email: c.email || "",
      address: c.address || "",
    });
  };

  const onDelete = async (id) => {
    if (!confirm("Delete this customer?")) return;
    try {
      await api(`/employee/customers/${id}`, "DELETE", undefined, token);
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="section-panel">
      <form className="form-card" onSubmit={onSubmit}>
        <h3>{editingId ? "Edit Customer" : "Add Customer"}</h3>
        <label>Name *</label>
        <input
          value={form.name}
          onChange={(e) => onChange("name", e.target.value)}
          required
        />
        <label>Phone *</label>
        <input
          value={form.phone}
          onChange={(e) => onChange("phone", e.target.value)}
          required
        />
        <label>Email</label>
        <input
          value={form.email}
          onChange={(e) => onChange("email", e.target.value)}
        />
        <label>Address</label>
        <input
          value={form.address}
          onChange={(e) => onChange("address", e.target.value)}
        />
        <div className="btn-row">
          <button type="submit" disabled={saving}>
            {saving ? "Saving..." : editingId ? "Update" : "Add Customer"}
          </button>
          {editingId && (
            <button
              type="button"
              className="btn-secondary"
              onClick={() => {
                setEditingId(null);
                setForm(emptyCustomer);
              }}
            >
              Cancel
            </button>
          )}
        </div>
        {error && <div className="error">{error}</div>}
      </form>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Phone</th>
              <th>Email</th>
              <th>Address</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {customers.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td>
                <td>{c.name}</td>
                <td>{c.phone}</td>
                <td>{c.email}</td>
                <td>{c.address}</td>
                <td>
                  <div className="btn-row">
                    <button
                      type="button"
                      className="btn-sm"
                      onClick={() => onEdit(c)}
                    >
                      Edit
                    </button>
                    <button
                      type="button"
                      className="btn-sm btn-danger"
                      onClick={() => onDelete(c.id)}
                    >
                      Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
            {customers.length === 0 && (
              <tr>
                <td colSpan={6} className="empty">
                  No customers yet. Add one above.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════
   EMPLOYEE: Test Drive Panel
   ═══════════════════════════════════════ */
const emptyTestDrive = {
  customerId: "",
  vehicleId: "",
  driveDate: "",
  driveTime: "",
  location: "",
};

function EmployeeTestDrivePanel({
  testDrives,
  token,
  reload,
  customers,
  vehicles,
}) {
  const [form, setForm] = useState(emptyTestDrive);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const onChange = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSaving(true);
    try {
      const payload = {
        ...form,
        customerId: Number(form.customerId),
        vehicleId: Number(form.vehicleId),
      };
      await api("/employee/test-drives", "POST", payload, token);
      setForm(emptyTestDrive);
      await reload();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const updateStatus = async (id, status) => {
    try {
      await api(
        `/employee/test-drives/${id}/status?status=${status}`,
        "PUT",
        {},
        token,
      );
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  const onDelete = async (id) => {
    if (!confirm("Delete this test drive?")) return;
    try {
      await api(`/employee/test-drives/${id}`, "DELETE", undefined, token);
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="section-panel">
      <form className="form-card" onSubmit={onSubmit}>
        <h3>Schedule Test Drive</h3>
        <label>Customer *</label>
        <select
          value={form.customerId}
          onChange={(e) => onChange("customerId", e.target.value)}
          required
        >
          <option value="">-- Select Customer --</option>
          {customers.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name} ({c.phone})
            </option>
          ))}
        </select>
        <label>Vehicle *</label>
        <select
          value={form.vehicleId}
          onChange={(e) => onChange("vehicleId", e.target.value)}
          required
        >
          <option value="">-- Select Vehicle --</option>
          {vehicles.map((v) => (
            <option key={v.id} value={v.id}>
              {v.model} {v.variant} ({v.vin})
            </option>
          ))}
        </select>
        <label>Date *</label>
        <input
          type="date"
          value={form.driveDate}
          onChange={(e) => onChange("driveDate", e.target.value)}
          required
        />
        <label>Time</label>
        <input
          type="time"
          value={form.driveTime}
          onChange={(e) => onChange("driveTime", e.target.value)}
        />
        <label>Location</label>
        <input
          value={form.location}
          onChange={(e) => onChange("location", e.target.value)}
          placeholder="e.g. Showroom"
        />
        <div className="btn-row">
          <button type="submit" disabled={saving}>
            {saving ? "Saving..." : "Schedule"}
          </button>
        </div>
        {error && <div className="error">{error}</div>}
      </form>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Customer</th>
              <th>Vehicle</th>
              <th>Date</th>
              <th>Time</th>
              <th>Location</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {testDrives.map((td) => {
              const custName =
                customers.find((c) => c.id === td.customerId)?.name ||
                td.customerId;
              const vehName = vehicles.find((v) => v.id === td.vehicleId);
              const vehLabel = vehName
                ? `${vehName.model} ${vehName.variant || ""}`
                : td.vehicleId;
              return (
                <tr key={td.id}>
                  <td>{td.id}</td>
                  <td>{custName}</td>
                  <td>{vehLabel}</td>
                  <td>{td.driveDate}</td>
                  <td>{td.driveTime}</td>
                  <td>{td.location}</td>
                  <td>
                    <span
                      className={`badge badge-${(td.status || "").toLowerCase()}`}
                    >
                      {td.status}
                    </span>
                  </td>
                  <td>
                    <div className="btn-row">
                      {td.status === "SCHEDULED" && (
                        <button
                          type="button"
                          className="btn-sm btn-success"
                          onClick={() => updateStatus(td.id, "COMPLETED")}
                        >
                          Complete
                        </button>
                      )}
                      {td.status === "SCHEDULED" && (
                        <button
                          type="button"
                          className="btn-sm btn-warning"
                          onClick={() => updateStatus(td.id, "CANCELLED")}
                        >
                          Cancel
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn-sm btn-danger"
                        onClick={() => onDelete(td.id)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              );
            })}
            {testDrives.length === 0 && (
              <tr>
                <td colSpan={8} className="empty">
                  No test drives yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════
   EMPLOYEE: Booking Panel
   ═══════════════════════════════════════ */
const emptyBooking = {
  customerId: "",
  vehicleId: "",
  amount: "",
  paymentMode: "",
  bookingDate: "",
};

function EmployeeBookingPanel({
  bookings,
  token,
  reload,
  customers,
  vehicles,
}) {
  const [form, setForm] = useState(emptyBooking);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const onChange = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSaving(true);
    try {
      const payload = {
        customerId: Number(form.customerId),
        vehicleId: Number(form.vehicleId),
        amount: form.amount ? Number(form.amount) : 0,
        paymentMode: form.paymentMode,
        bookingDate: form.bookingDate || null,
      };
      await api("/employee/bookings", "POST", payload, token);
      setForm(emptyBooking);
      await reload();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const updateStatus = async (id, status) => {
    try {
      await api(
        `/employee/bookings/${id}/status?status=${status}`,
        "PUT",
        {},
        token,
      );
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  const onDelete = async (id) => {
    if (!confirm("Delete this booking?")) return;
    try {
      await api(`/employee/bookings/${id}`, "DELETE", undefined, token);
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="section-panel">
      <form className="form-card" onSubmit={onSubmit}>
        <h3>Book a Car</h3>
        <label>Customer *</label>
        <select
          value={form.customerId}
          onChange={(e) => onChange("customerId", e.target.value)}
          required
        >
          <option value="">-- Select Customer --</option>
          {customers.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name} ({c.phone})
            </option>
          ))}
        </select>
        <label>Vehicle *</label>
        <select
          value={form.vehicleId}
          onChange={(e) => onChange("vehicleId", e.target.value)}
          required
        >
          <option value="">-- Select Vehicle --</option>
          {vehicles.map((v) => (
            <option key={v.id} value={v.id}>
              {v.model} {v.variant} — ₹
              {Number(v.exShowroomPrice).toLocaleString()}
            </option>
          ))}
        </select>
        <label>Booking Amount (₹)</label>
        <input
          type="number"
          value={form.amount}
          onChange={(e) => onChange("amount", e.target.value)}
          placeholder="e.g. 50000"
        />
        <label>Payment Mode</label>
        <select
          value={form.paymentMode}
          onChange={(e) => onChange("paymentMode", e.target.value)}
        >
          <option value="">-- Select --</option>
          <option value="CASH">Cash</option>
          <option value="UPI">UPI</option>
          <option value="CARD">Card</option>
          <option value="BANK_TRANSFER">Bank Transfer</option>
          <option value="CHEQUE">Cheque</option>
          <option value="FINANCE">Finance / Loan</option>
        </select>
        <label>Booking Date</label>
        <input
          type="date"
          value={form.bookingDate}
          onChange={(e) => onChange("bookingDate", e.target.value)}
        />
        <div className="btn-row">
          <button type="submit" disabled={saving}>
            {saving ? "Saving..." : "Create Booking"}
          </button>
        </div>
        {error && <div className="error">{error}</div>}
      </form>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Token</th>
              <th>Customer</th>
              <th>Vehicle</th>
              <th>Amount</th>
              <th>Payment</th>
              <th>Date</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((b) => {
              const custName =
                customers.find((c) => c.id === b.customerId)?.name ||
                b.customerId;
              const veh = vehicles.find((v) => v.id === b.vehicleId);
              const vehLabel = veh
                ? `${veh.model} ${veh.variant || ""}`
                : b.vehicleId;
              return (
                <tr key={b.id}>
                  <td>{b.id}</td>
                  <td>
                    <span className="token">{b.tokenId}</span>
                  </td>
                  <td>{custName}</td>
                  <td>{vehLabel}</td>
                  <td>₹{Number(b.amount || 0).toLocaleString()}</td>
                  <td>{b.paymentMode}</td>
                  <td>{b.bookingDate}</td>
                  <td>
                    <span
                      className={`badge badge-${(b.status || "").toLowerCase()}`}
                    >
                      {b.status}
                    </span>
                  </td>
                  <td>
                    <div className="btn-row">
                      {b.status === "PENDING" && (
                        <button
                          type="button"
                          className="btn-sm btn-success"
                          onClick={() => updateStatus(b.id, "CONFIRMED")}
                        >
                          Confirm
                        </button>
                      )}
                      {b.status === "CONFIRMED" && (
                        <button
                          type="button"
                          className="btn-sm btn-success"
                          onClick={() => updateStatus(b.id, "DELIVERED")}
                        >
                          Deliver
                        </button>
                      )}
                      {(b.status === "PENDING" || b.status === "CONFIRMED") && (
                        <button
                          type="button"
                          className="btn-sm btn-warning"
                          onClick={() => updateStatus(b.id, "CANCELLED")}
                        >
                          Cancel
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn-sm btn-danger"
                        onClick={() => onDelete(b.id)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              );
            })}
            {bookings.length === 0 && (
              <tr>
                <td colSpan={9} className="empty">
                  No bookings yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════
   EMPLOYEE: Inventory Panel
   ═══════════════════════════════════════ */
function EmployeeInventoryPanel({ inventory, token }) {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadSummary = async () => {
      try {
        const s = await api(
          "/employee/inventory-summary",
          "GET",
          undefined,
          token,
        );
        setSummary(s);
      } catch (err) {
        setError(err.message);
      }
    };
    loadSummary();
  }, [token]);

  return (
    <div className="section-panel">
      {summary && <DashboardCards report={summary} />}
      {error && <div className="error">{error}</div>}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>model</th>
              <th>variant</th>
              <th>vin</th>
              <th>stock</th>
              <th>status</th>
              <th>location type</th>
              <th>location name</th>
              <th>price</th>
            </tr>
          </thead>
          <tbody>
            {inventory.map((v) => (
              <tr key={v.id}>
                <td>{v.model}</td>
                <td>{v.variant}</td>
                <td>{v.vin}</td>
                <td>{v.stock}</td>
                <td>{v.status}</td>
                <td>{v.locationType}</td>
                <td>{v.locationName}</td>
                <td>Rs. {Number(v.exShowroomPrice || 0).toLocaleString()}</td>
              </tr>
            ))}
            {inventory.length === 0 && (
              <tr>
                <td colSpan={8} className="empty">
                  No vehicles found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════
   EMPLOYEE: Discounts Panel
   ═══════════════════════════════════════ */
function EmployeeDiscountsPanel({ discounts, vehicles }) {
  const today = new Date();
  return (
    <div className="section-panel">
      <div className="cards">
        <div className="card">
          <div className="card-key">Available Discounts</div>
          <div className="card-val">{discounts.length}</div>
        </div>
        <div className="card">
          <div className="card-key">Active Today</div>
          <div className="card-val">
            {
              discounts.filter(
                (d) =>
                  new Date(d.validFrom) <= today &&
                  new Date(d.validTo) >= today,
              ).length
            }
          </div>
        </div>
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>id</th>
              <th>type</th>
              <th>vehicle</th>
              <th>discount value</th>
              <th>valid from</th>
              <th>valid to</th>
              <th>max by role</th>
            </tr>
          </thead>
          <tbody>
            {discounts.map((d) => {
              const vehicle = vehicles.find((v) => v.id === d.vehicleId);
              return (
                <tr key={d.id}>
                  <td>{d.id}</td>
                  <td>{d.type}</td>
                  <td>
                    {vehicle
                      ? `${vehicle.model} ${vehicle.variant || ""}`
                      : d.vehicleId}
                  </td>
                  <td>Rs. {Number(d.value || 0).toLocaleString()}</td>
                  <td>{d.validFrom}</td>
                  <td>{d.validTo}</td>
                  <td>
                    Rs. {Number(d.maxAllowedByRole || 0).toLocaleString()}
                  </td>
                </tr>
              );
            })}
            {discounts.length === 0 && (
              <tr>
                <td colSpan={7} className="empty">
                  No discounts configured.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════
   EMPLOYEE: Exchange Panel
   ═══════════════════════════════════════ */
const emptyExchange = {
  customerId: "",
  targetVehicleId: "",
  oldVehicleModel: "",
  make: "",
  vehicleYear: "",
  mileage: "",
};

function EmployeeExchangePanel({
  exchanges,
  token,
  reload,
  customers,
  vehicles,
}) {
  const [form, setForm] = useState(emptyExchange);
  const [estimate, setEstimate] = useState(null);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const onChange = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const getEstimate = async () => {
    setError("");
    try {
      const result = await api(
        "/employee/exchanges/estimate",
        "POST",
        {
          targetVehicleId: Number(form.targetVehicleId),
          vehicleYear: form.vehicleYear ? Number(form.vehicleYear) : null,
          mileage: form.mileage ? Number(form.mileage) : null,
        },
        token,
      );
      setEstimate(result);
    } catch (err) {
      setError(err.message);
    }
  };

  const createExchange = async (e) => {
    e.preventDefault();
    if (!estimate) {
      setError("Get estimate first before creating exchange.");
      return;
    }
    setSaving(true);
    setError("");
    try {
      await api(
        "/employee/exchanges",
        "POST",
        {
          customerId: Number(form.customerId),
          targetVehicleId: Number(form.targetVehicleId),
          oldVehicleModel: form.oldVehicleModel,
          make: form.make,
          vehicleYear: form.vehicleYear ? Number(form.vehicleYear) : null,
          mileage: form.mileage ? Number(form.mileage) : null,
          estimatedValue: estimate.estimatedExchangeValue,
          status: "INSPECTION_PENDING",
          inspectionStatus: "NOT_BOOKED",
        },
        token,
      );
      setForm(emptyExchange);
      setEstimate(null);
      await reload();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const bookInspection = async (id) => {
    const date = window.prompt("Enter inspection date (YYYY-MM-DD)");
    if (!date) return;
    try {
      await api(
        `/employee/exchanges/${id}/book-inspection?date=${encodeURIComponent(date)}`,
        "PUT",
        {},
        token,
      );
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  const completeInspection = async (id) => {
    const finalValue = window.prompt("Enter final inspected exchange value");
    if (!finalValue) return;
    const notes = window.prompt("Inspection notes (optional)") || "";
    try {
      await api(
        `/employee/exchanges/${id}/complete-inspection?finalValue=${encodeURIComponent(finalValue)}&notes=${encodeURIComponent(notes)}`,
        "PUT",
        {},
        token,
      );
      await reload();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="section-panel">
      <form className="form-card" onSubmit={createExchange}>
        <h3>Exchange Car Workflow</h3>
        <label>Customer *</label>
        <select
          value={form.customerId}
          onChange={(e) => onChange("customerId", e.target.value)}
          required
        >
          <option value="">-- Select Customer --</option>
          {customers.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name} ({c.phone})
            </option>
          ))}
        </select>

        <label>New Car To Buy *</label>
        <select
          value={form.targetVehicleId}
          onChange={(e) => onChange("targetVehicleId", e.target.value)}
          required
        >
          <option value="">-- Select Vehicle --</option>
          {vehicles.map((v) => (
            <option key={v.id} value={v.id}>
              {v.model} {v.variant || ""}
            </option>
          ))}
        </select>

        <label>Old Car Model *</label>
        <input
          value={form.oldVehicleModel}
          onChange={(e) => onChange("oldVehicleModel", e.target.value)}
          required
        />
        <label>Make</label>
        <input
          value={form.make}
          onChange={(e) => onChange("make", e.target.value)}
        />
        <label>Year</label>
        <input
          type="number"
          value={form.vehicleYear}
          onChange={(e) => onChange("vehicleYear", e.target.value)}
        />
        <label>Mileage (km)</label>
        <input
          type="number"
          value={form.mileage}
          onChange={(e) => onChange("mileage", e.target.value)}
        />

        <div className="btn-row">
          <button type="button" onClick={getEstimate}>
            Get Est. Price
          </button>
          <button type="submit" disabled={saving}>
            {saving ? "Saving..." : "Create Exchange"}
          </button>
        </div>

        {estimate && (
          <div className="cards">
            <div className="card">
              <div className="card-key">Est. On-Road Price</div>
              <div className="card-val">
                Rs.{" "}
                {Number(estimate.estimatedOnRoadPrice || 0).toLocaleString()}
              </div>
            </div>
            <div className="card">
              <div className="card-key">Est. Exchange Value</div>
              <div className="card-val">
                Rs.{" "}
                {Number(estimate.estimatedExchangeValue || 0).toLocaleString()}
              </div>
            </div>
            <div className="card">
              <div className="card-key">Est. Net Payable</div>
              <div className="card-val">
                Rs. {Number(estimate.estimatedNetPayable || 0).toLocaleString()}
              </div>
            </div>
          </div>
        )}

        {error && <div className="error">{error}</div>}
      </form>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>id</th>
              <th>old car</th>
              <th>customer</th>
              <th>est. value</th>
              <th>inspection</th>
              <th>final value</th>
              <th>status</th>
              <th>actions</th>
            </tr>
          </thead>
          <tbody>
            {exchanges.map((x) => {
              const customer = customers.find((c) => c.id === x.customerId);
              return (
                <tr key={x.id}>
                  <td>{x.id}</td>
                  <td>{x.oldVehicleModel}</td>
                  <td>{customer ? customer.name : x.customerId}</td>
                  <td>Rs. {Number(x.estimatedValue || 0).toLocaleString()}</td>
                  <td>
                    {x.inspectionDate || "Not booked"} (
                    {x.inspectionStatus || "NOT_BOOKED"})
                  </td>
                  <td>Rs. {Number(x.finalValue || 0).toLocaleString()}</td>
                  <td>{x.status}</td>
                  <td>
                    <div className="btn-row">
                      {(x.inspectionStatus || "NOT_BOOKED") ===
                        "NOT_BOOKED" && (
                        <button
                          type="button"
                          className="btn-sm"
                          onClick={() => bookInspection(x.id)}
                        >
                          Book Inspection
                        </button>
                      )}
                      {(x.inspectionStatus || "") === "BOOKED" && (
                        <button
                          type="button"
                          className="btn-sm btn-success"
                          onClick={() => completeInspection(x.id)}
                        >
                          Complete
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
            {exchanges.length === 0 && (
              <tr>
                <td colSpan={8} className="empty">
                  No exchange records yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════
   Main App
   ═══════════════════════════════════════ */
export default function App() {
  const [session, setSession] = useState(null);
  const [active, setActive] = useState("");
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // shared lookup data for employee panels
  const [customers, setCustomers] = useState([]);
  const [vehicles, setVehicles] = useState([]);

  const menu = useMemo(
    () => (session ? roleMenus[session.role] || [] : []),
    [session],
  );

  const loadLookups = async () => {
    if (!session || session.role !== "EMPLOYEE") return;
    try {
      const [c, v] = await Promise.all([
        api("/employee/my-customers", "GET", undefined, session.token),
        api("/employee/inventory", "GET", undefined, session.token),
      ]);
      setCustomers(Array.isArray(c) ? c : []);
      setVehicles(Array.isArray(v) ? v : []);
    } catch {
      /* ignore */
    }
  };

  const load = async (item) => {
    setActive(item.key);
    setLoading(true);
    setError("");
    try {
      const result = await api(item.path, "GET", undefined, session.token);
      setData(result);
      if (session.role === "EMPLOYEE") await loadLookups();
    } catch (err) {
      setError(err.message);
      setData(null);
    } finally {
      setLoading(false);
    }
  };

  const reloadSection = async (path) => {
    const result = await api(path, "GET", undefined, session.token);
    setData(result);
    await loadLookups();
  };

  // load lookups on first employee login
  useEffect(() => {
    if (session?.role === "EMPLOYEE") loadLookups();
  }, [session]);

  const isEmp = session?.role === "EMPLOYEE";
  const isStats = isEmp && active === "stats";
  const isCustomers = isEmp && active === "customers";
  const isTestDrives = isEmp && active === "testdrives";
  const isBookings = isEmp && active === "bookings";
  const isInventory = isEmp && active === "inventory";
  const isDiscounts = isEmp && active === "discounts";
  const isExchanges = isEmp && active === "exchanges";

  if (!session) {
    return (
      <Login
        onLogin={(res) => {
          setSession(res);
          setData(null);
          setActive("");
        }}
      />
    );
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">DMS</div>
        <div className="role-label">{session.role}</div>
        <nav className="nav-links">
          {menu.map((m) => (
            <button
              key={m.key}
              className={active === m.key ? "active" : ""}
              onClick={() => load(m)}
            >
              {m.label}
            </button>
          ))}
        </nav>
        <button
          className="logout"
          onClick={() => {
            setSession(null);
            setActive("");
            setData(null);
          }}
        >
          Logout
        </button>
      </aside>

      <main className="main">
        <div className="topbar">
          <span>{session.email}</span>
          <span>User #{session.userId}</span>
        </div>

        {!active && (
          <div className="hint">
            Select a module from the sidebar to get started.
          </div>
        )}
        {loading && <div className="loading">Loading...</div>}
        {error && <div className="error">{error}</div>}

        {!loading && data && (active === "dashboard" || isStats) && (
          <DashboardCards report={data} />
        )}

        {!loading && data && isCustomers && (
          <EmployeeCustomerPanel
            customers={Array.isArray(data) ? data : []}
            token={session.token}
            reload={() => reloadSection("/employee/my-customers")}
          />
        )}

        {!loading && data && isTestDrives && (
          <EmployeeTestDrivePanel
            testDrives={Array.isArray(data) ? data : []}
            token={session.token}
            reload={() => reloadSection("/employee/my-test-drives")}
            customers={customers}
            vehicles={vehicles}
          />
        )}

        {!loading && data && isBookings && (
          <EmployeeBookingPanel
            bookings={Array.isArray(data) ? data : []}
            token={session.token}
            reload={() => reloadSection("/employee/my-bookings")}
            customers={customers}
            vehicles={vehicles}
          />
        )}

        {!loading && data && isInventory && (
          <EmployeeInventoryPanel
            inventory={Array.isArray(data) ? data : []}
            token={session.token}
          />
        )}

        {!loading && data && isDiscounts && (
          <EmployeeDiscountsPanel
            discounts={Array.isArray(data) ? data : []}
            vehicles={vehicles}
          />
        )}

        {!loading && data && isExchanges && (
          <EmployeeExchangePanel
            exchanges={Array.isArray(data) ? data : []}
            token={session.token}
            reload={() => reloadSection("/employee/exchanges")}
            customers={customers}
            vehicles={vehicles}
          />
        )}

        {!loading &&
          data &&
          active !== "dashboard" &&
          !isStats &&
          !isCustomers &&
          !isTestDrives &&
          !isBookings &&
          !isInventory &&
          !isDiscounts &&
          !isExchanges && <DataTable data={data} />}
      </main>
    </div>
  );
}
