import React, { useEffect, useState } from "react";
import TopBar from "../components/TopBar";
import { getInsights } from "../services/insightService";
import { formatNumber } from "../utils/units";

function RiskBadge({ risk }) {
  let className = "badge-status ";
  if (risk === "High") className += "badge-out";
  else if (risk === "Medium") className += "badge-low";
  else className += "badge-in";
  return <span className={className}>{risk} Risk</span>;
}

function Insights() {
  const [insights, setInsights] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadInsights();
  }, []);

  const loadInsights = async () => {
    try {
      setLoading(true);
      setError("");
      const data = await getInsights();
      setInsights(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <TopBar
        title="Smart Insights"
        subtitle="Demand prediction and restock recommendations (ML)"
        actionLabel="Refresh Insights"
        onAction={loadInsights}
      />

      {error && <div className="message-error">{error}</div>}
      {loading && <p className="small-muted">Loading insights...</p>}

      {!loading && insights.length === 0 && (
        <div className="card-box">
          <p className="small-muted mb-0">No products found. Add products and sales to see insights.</p>
        </div>
      )}

      <div className="row g-3">
        {insights.map((item) => (
          <div className="col-lg-6" key={item.productId}>
            <div className={`insight-card h-100 ${item.riskLevel === "High" ? "insight-focus" : ""}`}>
              <div className="d-flex justify-content-between align-items-start mb-2">
                <div>
                  <h5 className="mb-1">{item.productName}</h5>
                  <div className="small-muted">Current stock vs predicted demand</div>
                </div>
                <RiskBadge risk={item.riskLevel} />
              </div>

              <div className="row text-center my-3">
                <div className="col-4">
                  <div className="small-muted">Current Stock</div>
                  <div className="insight-metric">{formatNumber(item.currentStock)}</div>
                </div>
                <div className="col-4">
                  <div className="small-muted">Predicted Demand</div>
                  <div className="insight-metric metric-primary">{formatNumber(item.predictedDemand)}</div>
                </div>
                <div className="col-4">
                  <div className="small-muted">Suggested Restock</div>
                  <div className="insight-metric">{formatNumber(item.suggestedRestock)}</div>
                </div>
              </div>

              <div className="insight-highlight">
                <strong>Why:</strong> {item.explanation}
              </div>
              <div className="insight-model">
                {item.modelName} · {item.historyMonths} month(s) of history · avg error {Number(item.trainingError || 0).toFixed(1)}
              </div>
            </div>
          </div>
        ))}
      </div>
    </>
  );
}

export default Insights;
