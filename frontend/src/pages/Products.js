import React, { useEffect, useState } from "react";
import TopBar from "../components/TopBar";
import StatusBadge from "../components/StatusBadge";
import ConfirmModal from "../components/ConfirmModal";
import { getProducts, createProduct, updateProduct, deleteProduct } from "../services/productService";
import { UNIT_OPTIONS, unitLabel, formatNumber } from "../utils/units";

const emptyForm = { name: "", category: "", unitType: "UNIT", price: "", stockQuantity: "" };

function Products() {
  const [products, setProducts] = useState([]);
  const [filters, setFilters] = useState({ name: "", category: "", stockStatus: "" });
  const [form, setForm] = useState(emptyForm);
  const [customCategory, setCustomCategory] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    loadProducts();
    // eslint-disable-next-line
  }, []);

  const categories = [...new Set(products.map((p) => p.category).filter(Boolean))]
    .sort((a, b) => a.localeCompare(b));
  const selectedUnit = UNIT_OPTIONS.find((u) => u.value === form.unitType) || UNIT_OPTIONS[0];

  const loadProducts = async (overrideFilters) => {
    try {
      setError("");
      const data = await getProducts(overrideFilters || filters);
      setProducts(data);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleFilterChange = (e) => {
    setFilters({ ...filters, [e.target.name]: e.target.value });
  };

  const applyFilters = () => loadProducts(filters);

  const clearFilters = () => {
    const reset = { name: "", category: "", stockStatus: "" };
    setFilters(reset);
    loadProducts(reset);
  };

  const openAddForm = () => {
    setEditingId(null);
    setForm(emptyForm);
    setCustomCategory(categories.length === 0);
    setShowForm(true);
    setMessage("");
    setError("");
  };

  const openEditForm = (product) => {
    setEditingId(product.id);
    setForm({
      name: product.name,
      category: product.category,
      unitType: product.unitType || "UNIT",
      price: product.price,
      stockQuantity: product.stockQuantity,
    });
    setCustomCategory(false);
    setShowForm(true);
    setMessage("");
    setError("");
  };

  const handleFormChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleCategorySelect = (e) => {
    if (e.target.value === "__new__") {
      setCustomCategory(true);
      setForm({ ...form, category: "" });
    } else {
      setCustomCategory(false);
      setForm({ ...form, category: e.target.value });
    }
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");

    if (!form.name || !form.category || form.price === "" || form.stockQuantity === "") {
      setError("Please fill all fields.");
      return;
    }
    if (Number(form.price) < 0 || Number(form.stockQuantity) < 0) {
      setError("Price and stock cannot be negative.");
      return;
    }

    const payload = {
      name: form.name,
      category: form.category,
      unitType: form.unitType,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
    };

    try {
      if (editingId) {
        await updateProduct(editingId, payload);
        setMessage("Product updated successfully.");
      } else {
        await createProduct(payload);
        setMessage("Product added successfully.");
      }
      setShowForm(false);
      setForm(emptyForm);
      setEditingId(null);
      loadProducts();
    } catch (err) {
      setError(err.message);
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    const id = deleteTarget.id;
    setDeleteTarget(null);

    try {
      await deleteProduct(id);
      setMessage("Product deleted.");
      loadProducts();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <>
      <TopBar
        title="Products"
        subtitle="Manage your store products, units and stock"
        actionLabel="Add Product"
        onAction={openAddForm}
      />

      {message && <div className="message-success">{message}</div>}
      {error && <div className="message-error">{error}</div>}

      <div className="row g-3 mb-3 work-grid">
        {/* Add/Edit form */}
        {showForm && (
          <div className="col-lg-8">
            <div className="card-box form-card h-100">
              <div className="section-title">
                {editingId ? "Edit Product" : "Add New Product"}
                <span className="section-tag">Price per base unit</span>
              </div>
              <form onSubmit={handleSave}>
                <div className="row g-3">
                  <div className="col-md-3">
                    <label className="form-label">Product Name</label>
                    <input className="form-control" name="name" value={form.name} onChange={handleFormChange} />
                  </div>
                  <div className="col-md-3">
                    <label className="form-label">Category</label>
                    {customCategory || categories.length === 0 ? (
                      <input
                        className="form-control"
                        name="category"
                        value={form.category}
                        onChange={handleFormChange}
                        placeholder="Type a category"
                      />
                    ) : (
                      <select className="form-select" value={form.category} onChange={handleCategorySelect}>
                        <option value="">Select category</option>
                        {categories.map((category) => (
                          <option key={category} value={category}>{category}</option>
                        ))}
                        <option value="__new__">+ Type new category</option>
                      </select>
                    )}
                  </div>
                  <div className="col-md-2">
                    <label className="form-label">Unit Type</label>
                    <select className="form-select" name="unitType" value={form.unitType} onChange={handleFormChange}>
                      {UNIT_OPTIONS.map((option) => (
                        <option key={option.value} value={option.value}>{option.label}</option>
                      ))}
                    </select>
                  </div>
                  <div className="col-md-2">
                    <label className="form-label">Price (₹/{selectedUnit.short})</label>
                    <input
                      className="form-control"
                      type="number"
                      min="0"
                      step="0.01"
                      name="price"
                      value={form.price}
                      onChange={handleFormChange}
                    />
                  </div>
                  <div className="col-md-2">
                    <label className="form-label">Stock ({selectedUnit.short})</label>
                    <input
                      className="form-control"
                      type="number"
                      min="0"
                      step={form.unitType === "UNIT" ? "1" : "0.001"}
                      name="stockQuantity"
                      value={form.stockQuantity}
                      onChange={handleFormChange}
                    />
                  </div>
                  <div className="col-12 d-flex gap-2">
                    <button type="submit" className="btn btn-primary">{editingId ? "Update Product" : "Save Product"}</button>
                    <button type="button" className="btn btn-outline-secondary" onClick={() => setShowForm(false)}>Cancel</button>
                  </div>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Filters */}
        <div className={showForm ? "col-lg-4" : "col-12"}>
          <div className="card-box filter-card h-100">
            <div className="section-title">Find Products</div>
            <div className="row g-2">
              <div className="col-12">
                <label className="form-label">Search by name</label>
                <input className="form-control" name="name" value={filters.name} onChange={handleFilterChange} placeholder="Search product..." />
              </div>
              <div className="col-12">
                <label className="form-label">Category</label>
                <select className="form-select" name="category" value={filters.category} onChange={handleFilterChange}>
                  <option value="">All categories</option>
                  {categories.map((category) => (
                    <option key={category} value={category}>{category}</option>
                  ))}
                </select>
              </div>
              <div className="col-12">
                <label className="form-label">Stock Status</label>
                <select className="form-select" name="stockStatus" value={filters.stockStatus} onChange={handleFilterChange}>
                  <option value="">All</option>
                  <option value="In Stock">In Stock</option>
                  <option value="Low Stock">Low Stock</option>
                  <option value="Out of Stock">Out of Stock</option>
                </select>
              </div>
              <div className="col-12 d-flex gap-2 pt-1">
                <button className="btn btn-primary flex-fill" onClick={applyFilters}>Filter</button>
                <button className="btn btn-outline-secondary flex-fill" onClick={clearFilters}>Clear</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Products table */}
      <div className="card-box catalogue-card">
        <div className="section-title">
          Product Catalogue <span className="section-tag">{products.length} items</span>
        </div>
        <div className="table-wrap">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Name</th>
                <th>Category</th>
                <th>Unit</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {products.length === 0 && (
                <tr>
                  <td colSpan="7" className="empty-cell">
                    <strong>No products yet</strong>
                    <span>Add your first product to start recording sales.</span>
                  </td>
                </tr>
              )}
              {products.map((p) => (
                <tr key={p.id}>
                  <td className="fw-semibold">{p.name}</td>
                  <td><span className="category-chip">{p.category}</span></td>
                  <td><span className="unit-chip">{unitLabel(p.unitType)}</span></td>
                  <td>₹{formatNumber(p.price)} <span className="small-muted">/ {unitLabel(p.unitType)}</span></td>
                  <td className="fw-semibold">{formatNumber(p.stockQuantity)} <span className="small-muted">{unitLabel(p.unitType)}</span></td>
                  <td><StatusBadge status={p.stockStatus} /></td>
                  <td>
                    <button className="btn btn-sm btn-outline-primary me-2" onClick={() => openEditForm(p)}>Edit</button>
                    <button className="btn btn-sm btn-outline-danger" onClick={() => setDeleteTarget(p)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <ConfirmModal
        show={Boolean(deleteTarget)}
        title="Delete product?"
        message={`${deleteTarget?.name || "This product"} will be removed from your catalogue. This cannot be undone.`}
        confirmLabel="Delete"
        onConfirm={confirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </>
  );
}

export default Products;
