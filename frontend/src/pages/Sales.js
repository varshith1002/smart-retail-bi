import React, { useEffect, useState } from "react";
import TopBar from "../components/TopBar";
import ConfirmModal from "../components/ConfirmModal";
import ReceiptModal from "../components/ReceiptModal";
import { getProducts } from "../services/productService";
import { createSale, getSales } from "../services/salesService";
import { baseUnitOf, saleUnitsFor, toBaseQuantity, formatQuantity, formatNumber } from "../utils/units";

function formatMoney(value) {
  return "₹" + Number(value || 0).toLocaleString("en-IN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

const newLine = () => ({ productId: "", unit: "UNIT", quantity: "1" });

function Sales({ goTo, shop }) {
  const [products, setProducts] = useState([]);
  const [sales, setSales] = useState([]);
  const [items, setItems] = useState([newLine()]);
  const [pendingSale, setPendingSale] = useState(null);
  const [receipt, setReceipt] = useState(null);
  const [billSearch, setBillSearch] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    loadData();
    // eslint-disable-next-line
  }, []);

  const loadData = async () => {
    try {
      setError("");
      const [productData, salesData] = await Promise.all([getProducts(), getSales()]);
      setProducts(productData);
      setSales(salesData);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleItemChange = (index, field, value) => {
    const updated = [...items];
    if (field === "productId") {
      const product = products.find((p) => String(p.id) === String(value));
      updated[index] = {
        ...updated[index],
        productId: value,
        unit: product ? baseUnitOf(product) : "UNIT",
      };
    } else {
      updated[index][field] = value;
    }
    setItems(updated);
  };

  const addItemRow = () => setItems([...items, newLine()]);

  const removeItemRow = (index) => {
    if (items.length === 1) return;
    setItems(items.filter((_, i) => i !== index));
  };

  // Live preview using the same base-unit conversion as the backend.
  const calculateTotal = () => items.reduce((total, item) => {
    const product = products.find((p) => String(p.id) === String(item.productId));
    const quantity = Number(item.quantity || 0);
    if (!product || quantity <= 0) return total;
    return total + Number(product.price) * toBaseQuantity(quantity, item.unit);
  }, 0);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");

    for (const item of items) {
      if (!item.productId) {
        setError("Please select a product for each row.");
        return;
      }
      if (!item.quantity || Number(item.quantity) <= 0) {
        setError("Quantity must be greater than 0.");
        return;
      }
    }

    if (products.length === 0) {
      setError("Add products first, then record a sale.");
      return;
    }

    setPendingSale({
      payload: {
        items: items.map((item) => {
          const product = products.find((p) => String(p.id) === String(item.productId));
          return {
            productId: Number(item.productId),
            quantity: Number(item.quantity),
            unit: item.unit || baseUnitOf(product),
          };
        }),
      },
      total: calculateTotal(),
      count: items.length,
    });
  };

  const confirmSale = async () => {
    if (!pendingSale) return;
    const saleRequest = pendingSale;
    setPendingSale(null);
    setBusy(true);
    setError("");

    try {
      const savedSale = await createSale(saleRequest.payload);
      setReceipt(savedSale);
      setMessage("Bill saved. Stock updated.");
      setItems([newLine()]);
      loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const handleReturnUpdated = async (updatedSale) => {
    setReceipt(updatedSale);
    setSales((previous) => previous.map((sale) => (
      sale.id === updatedSale.id ? updatedSale : sale
    )));
    setMessage("Return recorded. Product stock restored.");
    try {
      setProducts(await getProducts());
    } catch (err) {
      setError(err.message);
    }
  };

  const searchText = billSearch.trim().toLowerCase();
  const filteredSales = !searchText ? sales : sales.filter((sale) => {
    const text = [
      `BILL-#${sale.id}`,
      String(sale.id),
      new Date(sale.saleDate).toLocaleString(),
      String(sale.totalAmount),
      ...(sale.items || []).map((item) => `${item.productName} ${item.displayUnit || ""}`),
    ].join(" ").toLowerCase();
    return text.includes(searchText);
  });

  return (
    <>
      <TopBar title="Sales" subtitle="Billing desk and saved bills" />

      {message && <div className="message-success">{message}</div>}
      {error && <div className="message-error">{error}</div>}

      {products.length === 0 && (
        <div className="empty-strip">
          <span>Your product list is empty. Add a product before recording a sale.</span>
          {goTo && <button className="btn btn-sm btn-primary" onClick={() => goTo("products")}>Add Product</button>}
        </div>
      )}

      <div className="row g-3">
        {/* Billing form */}
        <div className="col-lg-5">
          <div className="card-box billing-card">
            <div className="section-title">New Sale <span className="section-tag">Billing desk</span></div>
            <form onSubmit={handleSubmit}>
              {items.map((item, index) => {
                const selectedProduct = products.find((p) => String(p.id) === String(item.productId));
                const units = saleUnitsFor(selectedProduct || { unitType: "UNIT" });
                return (
                  <div key={index} className="sale-line">
                    <div className="row g-2 align-items-end">
                      <div className="col-7">
                        <label className="form-label">Product</label>
                        <select
                          className="form-select"
                          value={item.productId}
                          onChange={(e) => handleItemChange(index, "productId", e.target.value)}
                        >
                          <option value="">Select product</option>
                          {products.map((p) => (
                            <option key={p.id} value={p.id}>
                              {p.name} (Stock: {formatNumber(p.stockQuantity)} {p.unitType === "KG" ? "kg" : p.unitType === "LITRE" ? "L" : "pc"})
                            </option>
                          ))}
                        </select>
                      </div>
                      <div className="col-5">
                        <label className="form-label">Unit</label>
                        <select
                          className="form-select"
                          value={item.unit}
                          onChange={(e) => handleItemChange(index, "unit", e.target.value)}
                        >
                          {units.map((unit) => (
                            <option key={unit.value} value={unit.value}>{unit.label}</option>
                          ))}
                        </select>
                      </div>
                      <div className="col-12">
                        <label className="form-label">Quantity</label>
                        <input
                          className="form-control"
                          type="number"
                          min="0.001"
                          step="0.001"
                          value={item.quantity}
                          onChange={(e) => handleItemChange(index, "quantity", e.target.value)}
                        />
                      </div>
                    </div>
                    <div className="d-flex justify-content-between align-items-center mt-2">
                      <span className="small-muted">
                        Price: {selectedProduct ? `${formatMoney(selectedProduct.price)} / ${baseUnitOf(selectedProduct)}` : "—"}
                      </span>
                      {items.length > 1 && (
                        <button type="button" className="btn btn-sm btn-link text-danger" onClick={() => removeItemRow(index)}>
                          Remove
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}

              <button type="button" className="btn btn-outline-secondary btn-sm mb-3" onClick={addItemRow}>
                + Add another product
              </button>

              <div className="billing-total">
                <div>
                  <div className="small-muted">Bill Total</div>
                  <div className="billing-amount">{formatMoney(calculateTotal())}</div>
                </div>
                <button type="submit" className="btn btn-primary" disabled={busy || products.length === 0}>
                  Confirm & Save Sale
                </button>
              </div>
            </form>
          </div>
        </div>

        {/* Saved bills */}
        <div className="col-lg-7">
          <div className="card-box history-card">
            <div className="d-flex justify-content-between align-items-center gap-3 mb-3">
              <div className="section-title mb-0">
                Saved Bills <span className="section-tag">{sales.length} bills</span>
              </div>
              <input
                className="form-control bill-search"
                value={billSearch}
                onChange={(e) => setBillSearch(e.target.value)}
                placeholder="Find bill #, date or product"
              />
            </div>
            <div className="table-wrap">
              <table className="table align-middle">
                <thead>
                  <tr>
                    <th>Bill</th>
                    <th>Date</th>
                    <th>Items</th>
                    <th className="text-end">Net Total</th>
                    <th className="text-end">Bill</th>
                  </tr>
                </thead>
                <tbody>
                  {sales.length === 0 && (
                    <tr>
                      <td colSpan="5" className="empty-cell">
                        <strong>No saved bills yet</strong>
                        <span>Record a sale to create your first bill.</span>
                      </td>
                    </tr>
                  )}
                  {sales.length > 0 && filteredSales.length === 0 && (
                    <tr>
                      <td colSpan="5" className="small-muted">No bill matches “{billSearch}”.</td>
                    </tr>
                  )}
                  {filteredSales.map((sale) => (
                    <tr key={sale.id}>
                      <td><span className="bill-chip">BILL-#{sale.id}</span></td>
                      <td>{new Date(sale.saleDate).toLocaleString()}</td>
                      <td>
                        {sale.items
                          ? sale.items.map((i) => `${i.productName} ${formatQuantity(i.displayQuantity ?? i.quantity, i.displayUnit)}`).join(", ")
                          : "-"}
                      </td>
                      <td className="text-end fw-semibold">{formatMoney(sale.netTotal ?? sale.totalAmount)}</td>
                      <td className="text-end">
                        <button className="btn btn-sm btn-outline-primary" onClick={() => setReceipt(sale)}>
                          View Bill
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      <ConfirmModal
        show={Boolean(pendingSale)}
        title="Confirm this sale?"
        message={`${pendingSale?.count || 0} item line(s) · Total ${formatMoney(pendingSale?.total || 0)}. Stock will be reduced automatically.`}
        confirmLabel="Save Sale"
        onConfirm={confirmSale}
        onCancel={() => setPendingSale(null)}
      />

      <ReceiptModal
        show={Boolean(receipt)}
        sale={receipt}
        shop={shop}
        onClose={() => setReceipt(null)}
        onUpdated={handleReturnUpdated}
      />
    </>
  );
}

export default Sales;
