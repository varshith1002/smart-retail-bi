import React, { useEffect, useState } from "react";
import { returnSaleItem } from "../services/salesService";
import { formatQuantity, toDisplayQuantity } from "../utils/units";

function formatMoney(value) {
  return "₹" + Number(value || 0).toLocaleString("en-IN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function ReceiptModal({ show, sale, shop, onClose, onUpdated }) {
  const [returningId, setReturningId] = useState(null);
  const [returnQty, setReturnQty] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    setReturningId(null);
    setReturnQty("");
    setError("");
  }, [sale?.id]);

  if (!show || !sale) return null;

  const submitReturn = async (e) => {
    e.preventDefault();
    if (!returnQty || Number(returnQty) <= 0) {
      setError("Enter a return quantity greater than 0.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const updated = await returnSaleItem(returningId, Number(returnQty));
      onUpdated?.(updated);
      setReturningId(null);
      setReturnQty("");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const startReturn = (item) => {
    setReturningId(returningId === item.id ? null : item.id);
    setReturnQty("");
    setError("");
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-card receipt-card" onClick={(e) => e.stopPropagation()}>
        <div className="receipt-top">
          <div>
            <div className="auth-kicker">SAVED BILL</div>
            <h4>{shop?.shopName || "Smart Retail"}</h4>
            <div className="small-muted">
              {shop?.phone ? `${shop.phone} · ` : ""}{shop?.address || "Grocery billing"}
            </div>
            <div className="bill-chip mt-2">BILL-#{sale.id}</div>
          </div>
          <button className="btn-close" onClick={onClose} aria-label="Close"></button>
        </div>

        <div className="receipt-date small-muted">
          {new Date(sale.saleDate).toLocaleString()}
        </div>

        {error && <div className="message-error mt-3 mb-0">{error}</div>}

        <div className="table-wrap mt-3">
          <table className="table table-sm bill-table mb-0">
            <thead>
              <tr>
                <th>Item</th>
                <th className="text-center">Sold</th>
                <th className="text-center">Returned</th>
                <th className="text-center">Net</th>
                <th className="text-end">Net Amount</th>
                <th className="text-end">Action</th>
              </tr>
            </thead>
            <tbody>
              {(sale.items || []).map((item, index) => {
                const unit = item.displayUnit || "UNIT";
                const soldDisplay = Number(item.displayQuantity ?? item.quantity ?? 0);
                const returnedDisplay = Number(
                  item.returnedDisplayQuantity ?? toDisplayQuantity(item.returnedQuantity, unit)
                );
                const netDisplay = Number(
                  item.netDisplayQuantity ?? toDisplayQuantity(item.netQuantity, unit)
                );
                const remaining = Math.max(0, soldDisplay - returnedDisplay);

                return (
                  <React.Fragment key={item.id ?? index}>
                    <tr>
                      <td>
                        <div className="fw-semibold">{item.productName}</div>
                        <div className="small-muted">{formatMoney(item.unitPrice)} / base unit</div>
                      </td>
                      <td className="text-center">{formatQuantity(soldDisplay, unit)}</td>
                      <td className="text-center">
                        {returnedDisplay > 0
                          ? <span className="returned-chip">{formatQuantity(returnedDisplay, unit)}</span>
                          : "-"}
                      </td>
                      <td className="text-center fw-semibold">{formatQuantity(netDisplay, unit)}</td>
                      <td className="text-end fw-semibold">{formatMoney(item.netLineTotal ?? item.lineTotal)}</td>
                      <td className="text-end">
                        {remaining > 0 ? (
                          <button className="btn btn-sm btn-outline-primary" onClick={() => startReturn(item)}>
                            {returningId === item.id ? "Cancel" : "Return"}
                          </button>
                        ) : (
                          <span className="badge-status badge-in">Returned</span>
                        )}
                      </td>
                    </tr>
                    {returningId === item.id && (
                      <tr className="return-row">
                        <td colSpan="6">
                          <form className="d-flex flex-wrap align-items-end gap-2" onSubmit={submitReturn}>
                            <div>
                              <label className="form-label small-muted">Return qty ({unit})</label>
                              <input
                                className="form-control form-control-sm"
                                type="number"
                                min="0.001"
                                max={remaining}
                                step="0.001"
                                value={returnQty}
                                onChange={(e) => setReturnQty(e.target.value)}
                                autoFocus
                              />
                            </div>
                            <div className="small-muted pb-2">Max: {formatQuantity(remaining, unit)}</div>
                            <button className="btn btn-sm btn-primary pb-2" disabled={busy}>
                              {busy ? "Saving..." : "Confirm Return"}
                            </button>
                          </form>
                        </td>
                      </tr>
                    )}
                  </React.Fragment>
                );
              })}
            </tbody>
          </table>
        </div>

        <div className="bill-totals">
          <div><span>Original Total</span><strong>{formatMoney(sale.totalAmount)}</strong></div>
          <div className="returned-total"><span>Returned Amount</span><strong>{formatMoney(sale.returnedAmount)}</strong></div>
          <div className="receipt-total"><span>Net Total</span><strong>{formatMoney(sale.netTotal ?? sale.totalAmount)}</strong></div>
        </div>

        <div className="bill-note small-muted">
          Saved in your database. Keep BILL-#{sale.id} for future returns or exchanges.
        </div>

        <button className="btn btn-primary w-100 mt-3" onClick={onClose}>Done</button>
      </div>
    </div>
  );
}

export default ReceiptModal;
