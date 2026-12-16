import React, { useEffect, useState } from "react";
import TopBar from "../components/TopBar";
import StatCard from "../components/StatCard";
import StatusBadge from "../components/StatusBadge";
import { getDashboard } from "../services/dashboardService";
import { formatQuantity, formatNumber } from "../utils/units";

function formatMoney(value) {
  return "₹" + Number(value || 0).toLocaleString("en-IN");
}

function Dashboard({ goTo }) {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      setError("");
      const result = await getDashboard();
      setData(result);
    } catch (err) {
      setError(err.message);
    }
  };

  if (error) {
    return (
      <>
        <TopBar title="Dashboard" subtitle="Business overview" />
        <div className="message-error">{error}</div>
      </>
    );
  }

  if (!data) {
    return (
      <>
        <TopBar title="Dashboard" subtitle="Business overview" />
        <p className="small-muted">Loading dashboard...</p>
      </>
    );
  }

  const monthly = data.monthlyRevenue || [];
  const maxRevenue = Math.max(1, ...monthly.map((m) => Number(m.revenue)));

  const latestRevenue = monthly.length ? Number(monthly[monthly.length - 1].revenue) : 0;
  const previousRevenue = monthly.length > 1 ? Number(monthly[monthly.length - 2].revenue) : 0;
  let comparisonText = "No sales trend yet";
  if (previousRevenue > 0) {
    const change = ((latestRevenue - previousRevenue) / previousRevenue) * 100;
    comparisonText = `${change >= 0 ? "↑" : "↓"} ${Math.abs(change).toFixed(1)}% vs previous recorded month`;
  } else if (latestRevenue > 0) {
    comparisonText = "↑ First recorded sales month";
  }

  return (
    <>
      <TopBar
        title="Dashboard"
        subtitle="Quick view of your store performance"
        actionLabel="New Sale"
        onAction={() => goTo("sales")}
      />

      {/* Hero + compact KPI tiles */}
      <div className="row g-3 mb-4">
        <div className="col-12">
          <StatCard
            label="Revenue Pulse"
            value={formatMoney(data.totalRevenue)}
            hint={`All recorded sales · ${comparisonText}`}
            tone="hero"
          />
        </div>
        <div className="col-md-4">
          <StatCard label="Bills Recorded" value={data.totalSales} hint="Lifetime count" tone="primary" />
        </div>
        <div className="col-md-4">
          <StatCard label="Catalogue" value={data.totalProducts} hint="Products in stock list" tone="soft" />
        </div>
        <div className="col-md-4">
          <StatCard label="Needs Attention" value={data.lowStockCount} hint="Low or out of stock" tone="warn" />
        </div>
      </div>

      <div className="row g-3">
        {/* Monthly revenue chart (simple bars) */}
        <div className="col-lg-8">
          <div className="card-box chart-card h-100">
            <div className="section-title">Revenue Pulse <span className="section-tag">Last 6 months</span></div>
            {(!data.monthlyRevenue || data.monthlyRevenue.length === 0) && (
              <p className="small-muted mb-0">No sales data yet.</p>
            )}
            {(data.monthlyRevenue || []).map((item) => (
              <div className="chart-row" key={item.month}>
                <div className="chart-label">{item.month}</div>
                <div className="chart-bar-wrap">
                  <div
                    className="chart-bar"
                    style={{ width: `${(Number(item.revenue) / maxRevenue) * 100}%` }}
                  ></div>
                </div>
                <div className="chart-value">{formatMoney(item.revenue)}</div>
              </div>
            ))}
          </div>
        </div>

        {/* Low stock products */}
        <div className="col-lg-4">
          <div className="card-box attention-card h-100">
            <div className="section-title">Needs Attention <span className="section-tag">Stock watch</span></div>
            {(!data.lowStockProducts || data.lowStockProducts.length === 0) && (
              <p className="small-muted mb-0">All products have healthy stock.</p>
            )}
            {(data.lowStockProducts || []).map((p) => (
              <div key={p.id} className="d-flex justify-content-between align-items-center mb-2">
                <div>
                  <div>{p.name}</div>
                  <div className="small-muted">Stock: {formatNumber(p.stockQuantity)} {p.unitType === "KG" ? "kg" : p.unitType === "LITRE" ? "L" : "pc"}</div>
                </div>
                <StatusBadge status={p.stockStatus} />
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Recent sales */}
      <div className="card-box recent-card mt-3">
        <div className="section-title">Recent Sales <span className="section-tag">Latest bills</span></div>
        <div className="table-wrap">
          <table className="table table-sm align-middle mb-0">
            <thead>
              <tr>
                <th>Sale ID</th>
                <th>Date</th>
                <th>Items</th>
                <th>Total</th>
              </tr>
            </thead>
            <tbody>
              {(!data.recentSales || data.recentSales.length === 0) && (
                <tr>
                  <td colSpan="4" className="small-muted">No sales recorded yet.</td>
                </tr>
              )}
              {(data.recentSales || []).map((sale) => (
                <tr key={sale.id}>
                  <td><span className="bill-chip">BILL-#{sale.id}</span></td>
                  <td>{new Date(sale.saleDate).toLocaleString()}</td>
                  <td>{sale.items ? sale.items.map((i) => `${i.productName} ${formatQuantity(i.displayQuantity ?? i.quantity, i.displayUnit)}`).join(", ") : "-"}</td>
                  <td className="fw-semibold">{formatMoney(sale.netTotal ?? sale.totalAmount)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

export default Dashboard;
