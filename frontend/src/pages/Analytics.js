import React, { useEffect, useState } from "react";
import TopBar from "../components/TopBar";
import { getAnalytics } from "../services/analyticsService";
import { formatNumber } from "../utils/units";

function formatMoney(value) {
  return "₹" + Number(value || 0).toLocaleString("en-IN");
}

function ChangeBadge({ value }) {
  const change = Number(value || 0);
  const className = change > 0 ? "up" : change < 0 ? "down" : "flat";
  const mark = change > 0 ? "↑" : change < 0 ? "↓" : "→";
  return <span className={`change-badge ${className}`}>{mark} {Math.abs(change).toFixed(1)}%</span>;
}

function Analytics() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    loadAnalytics();
  }, []);

  const loadAnalytics = async () => {
    try {
      setError("");
      setData(await getAnalytics());
    } catch (err) {
      setError(err.message);
    }
  };

  if (error) {
    return (
      <>
        <TopBar title="Analytics" subtitle="Understand sales performance" />
        <div className="message-error">{error}</div>
      </>
    );
  }

  if (!data) {
    return (
      <>
        <TopBar title="Analytics" subtitle="Understand sales performance" />
        <p className="small-muted">Loading analytics...</p>
      </>
    );
  }

  const maxRevenue = Math.max(1, ...(data.monthlyRevenue || []).map((m) => Number(m.revenue)));

  return (
    <>
      <TopBar
        title="Analytics"
        subtitle="Compare this month's movement with the previous period"
        actionLabel="Refresh"
        onAction={loadAnalytics}
      />

      {/* Period comparison */}
      <div className="row g-3 mb-3">
        <div className="col-md-6">
          <div className="card-box period-card">
            <div className="section-title">Current Period <span className="section-tag">Last 30 days</span></div>
            <div className="period-line">
              <span>Revenue</span>
              <strong>{formatMoney(data.currentPeriod?.totalRevenue)}</strong>
              <ChangeBadge value={data.currentPeriod?.revenueChangePercent} />
            </div>
            <div className="period-line">
              <span>Bills</span>
              <strong>{data.currentPeriod?.totalSales}</strong>
              <ChangeBadge value={data.currentPeriod?.salesChangePercent} />
            </div>
          </div>
        </div>
        <div className="col-md-6">
          <div className="card-box">
            <div className="section-title">Previous Period <span className="section-tag">Prior 30 days</span></div>
            <p className="small-muted mb-1">{data.previousPeriod?.label}</p>
            <div className="period-line">
              <span>Revenue</span>
              <strong>{formatMoney(data.previousPeriod?.totalRevenue)}</strong>
            </div>
            <div className="period-line">
              <span>Bills</span>
              <strong>{data.previousPeriod?.totalSales}</strong>
            </div>
          </div>
        </div>
      </div>

      <div className="row g-3">
        {/* Monthly revenue trend */}
        <div className="col-lg-6">
          <div className="card-box h-100">
            <div className="section-title">Monthly Revenue Trend</div>
            {(!data.monthlyRevenue || data.monthlyRevenue.length === 0) && (
              <p className="small-muted mb-0">No data available yet.</p>
            )}
            {(data.monthlyRevenue || []).map((item) => (
              <div className="chart-row" key={item.month}>
                <div className="chart-label">{item.month}</div>
                <div className="chart-bar-wrap">
                  <div className="chart-bar" style={{ width: `${(Number(item.revenue) / maxRevenue) * 100}%` }}></div>
                </div>
                <div className="chart-value">{formatMoney(item.revenue)}</div>
              </div>
            ))}
          </div>
        </div>

        {/* Best selling */}
        <div className="col-lg-3">
          <div className="card-box h-100">
            <div className="section-title">Best Sellers</div>
            <table className="table table-sm mb-0">
              <thead>
                <tr><th>Product</th><th className="text-end">Qty</th></tr>
              </thead>
              <tbody>
                {(data.bestSelling || []).length === 0 && (
                  <tr><td colSpan="2" className="small-muted">No data</td></tr>
                )}
                {(data.bestSelling || []).map((p, i) => (
                  <tr key={i}>
                    <td>{p.productName}</td>
                    <td className="text-end">{formatNumber(p.quantitySold)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Slow moving */}
        <div className="col-lg-3">
          <div className="card-box h-100">
            <div className="section-title">Slow Movers</div>
            <table className="table table-sm mb-0">
              <thead>
                <tr><th>Product</th><th className="text-end">Qty</th></tr>
              </thead>
              <tbody>
                {(data.slowMoving || []).length === 0 && (
                  <tr><td colSpan="2" className="small-muted">No data</td></tr>
                )}
                {(data.slowMoving || []).map((p, i) => (
                  <tr key={i}>
                    <td>{p.productName}</td>
                    <td className="text-end">{formatNumber(p.quantitySold)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </>
  );
}

export default Analytics;
