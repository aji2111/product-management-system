import { useCallback, useEffect, useState } from "react";
import axiosClient from "../../../api/axiosClient";
import { useAuth } from "../../auth/context/AuthContext";
import ProductFormModal from "../components/ProductFormModal";

const formatPrice = (value) =>
  new Intl.NumberFormat("id-ID", { style: "currency", currency: "IDR" }).format(value);

export default function ProductsPage() {
  const { isAdmin } = useAuth();
  const [products, setProducts] = useState([]);
  const [pageInfo, setPageInfo] = useState({ pageNumber: 0, totalPages: 0, totalElements: 0 });
  const [filters, setFilters] = useState({
    keyword: "",
    minPrice: "",
    maxPrice: "",
    sortBy: "createdAt",
    sortDir: "desc",
  });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [showModal, setShowModal] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);

  const fetchProducts = useCallback(async (targetPage = page, activeFilters = filters) => {
    setLoading(true);
    setError("");
    try {
      const params = {
        page: targetPage,
        size: 10,
        sortBy: activeFilters.sortBy,
        sortDir: activeFilters.sortDir,
      };
      if (activeFilters.keyword.trim()) params.keyword = activeFilters.keyword.trim();
      if (activeFilters.minPrice !== "") params.minPrice = activeFilters.minPrice;
      if (activeFilters.maxPrice !== "") params.maxPrice = activeFilters.maxPrice;

      const { data } = await axiosClient.get("/products", { params });
      setProducts(data.data.content);
      setPageInfo({
        pageNumber: data.data.pageNumber,
        totalPages: data.data.totalPages,
        totalElements: data.data.totalElements,
      });
    } catch (err) {
      setError(
        err.response?.data?.errorMessage ||
          err.response?.data?.message ||
          "Failed to load products."
      );
    } finally {
      setLoading(false);
    }
  }, [page, filters]);

  useEffect(() => {
    fetchProducts(page, filters);
  }, [page]);

  const handleFilterSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    fetchProducts(0, filters);
  };

  const handleResetFilter = () => {
    const reset = { keyword: "", minPrice: "", maxPrice: "", sortBy: "createdAt", sortDir: "desc" };
    setFilters(reset);
    setPage(0);
    fetchProducts(0, reset);
  };

  const handleSave = async (payload) => {
    if (editingProduct) {
      await axiosClient.put(`/products/${editingProduct.id}`, payload);
    } else {
      await axiosClient.post("/products", payload);
    }
    fetchProducts(page, filters);
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this product?")) return;
    try {
      await axiosClient.delete(`/products/${id}`);
      fetchProducts(page, filters);
    } catch (err) {
      setError(err.response?.data?.errorMessage || "Failed to delete product.");
    }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <div>
          <h4 className="mb-0">Products</h4>
          <small className="text-muted">{pageInfo.totalElements} item(s) found</small>
        </div>
        {isAdmin && (
          <button
            className="btn btn-primary"
            onClick={() => {
              setEditingProduct(null);
              setShowModal(true);
            }}
          >
            + Add Product
          </button>
        )}
      </div>

      <form className="card card-body mb-4 shadow-sm" onSubmit={handleFilterSubmit}>
        <div className="row g-2 align-items-end">
          <div className="col-md-3">
            <label className="form-label small mb-1">Search Name</label>
            <input
              type="text"
              className="form-control form-control-sm"
              placeholder="e.g. MacBook"
              value={filters.keyword}
              onChange={(e) => setFilters({ ...filters, keyword: e.target.value })}
            />
          </div>
          <div className="col-md-2">
            <label className="form-label small mb-1">Min Price</label>
            <input
              type="number"
              className="form-control form-control-sm"
              min="0"
              value={filters.minPrice}
              onChange={(e) => setFilters({ ...filters, minPrice: e.target.value })}
            />
          </div>
          <div className="col-md-2">
            <label className="form-label small mb-1">Max Price</label>
            <input
              type="number"
              className="form-control form-control-sm"
              min="0"
              value={filters.maxPrice}
              onChange={(e) => setFilters({ ...filters, maxPrice: e.target.value })}
            />
          </div>
          <div className="col-md-2">
            <label className="form-label small mb-1">Sort</label>
            <select
              className="form-select form-select-sm"
              value={`${filters.sortBy}-${filters.sortDir}`}
              onChange={(e) => {
                const [sortBy, sortDir] = e.target.value.split("-");
                setFilters({ ...filters, sortBy, sortDir });
              }}
            >
              <option value="createdAt-desc">Newest</option>
              <option value="createdAt-asc">Oldest</option>
              <option value="price-asc">Price: Low to High</option>
              <option value="price-desc">Price: High to Low</option>
              <option value="name-asc">Name: A-Z</option>
            </select>
          </div>
          <div className="col-md-3 d-flex gap-2">
            <button type="submit" className="btn btn-sm btn-dark flex-grow-1">
              Filter
            </button>
            <button type="button" className="btn btn-sm btn-outline-secondary" onClick={handleResetFilter}>
              Reset
            </button>
          </div>
        </div>
      </form>

      {error && <div className="alert alert-danger py-2">{error}</div>}

      <div className="table-responsive card shadow-sm">
        <table className="table table-hover mb-0 align-middle">
          <thead className="table-light">
            <tr>
              <th>#</th>
              <th>Name</th>
              <th>Description</th>
              <th className="text-end">Price</th>
              {isAdmin && <th className="text-center">Actions</th>}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan={isAdmin ? 5 : 4} className="text-center py-4">
                  Loading...
                </td>
              </tr>
            ) : products.length === 0 ? (
              <tr>
                <td colSpan={isAdmin ? 5 : 4} className="text-center py-4 text-muted">
                  No products found.
                </td>
              </tr>
            ) : (
              products.map((p, idx) => (
                <tr key={p.id}>
                  <td>{pageInfo.pageNumber * 10 + idx + 1}</td>
                  <td className="fw-semibold">{p.name}</td>
                  <td className="text-muted small">{p.description || "-"}</td>
                  <td className="text-end">{formatPrice(p.price)}</td>
                  {isAdmin && (
                    <td className="text-center">
                      <button
                        className="btn btn-sm btn-outline-primary me-2"
                        onClick={() => {
                          setEditingProduct(p);
                          setShowModal(true);
                        }}
                      >
                        Edit
                      </button>
                      <button
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleDelete(p.id)}
                      >
                        Delete
                      </button>
                    </td>
                  )}
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {pageInfo.totalPages > 1 && (
        <div className="d-flex justify-content-between align-items-center mt-3">
          <button
            className="btn btn-sm btn-outline-dark"
            disabled={pageInfo.pageNumber === 0}
            onClick={() => setPage((p) => p - 1)}
          >
            Previous
          </button>
          <span className="small text-muted">
            Page {pageInfo.pageNumber + 1} of {pageInfo.totalPages}
          </span>
          <button
            className="btn btn-sm btn-outline-dark"
            disabled={pageInfo.pageNumber + 1 >= pageInfo.totalPages}
            onClick={() => setPage((p) => p + 1)}
          >
            Next
          </button>
        </div>
      )}

      <ProductFormModal
        show={showModal}
        initialData={editingProduct}
        onClose={() => setShowModal(false)}
        onSubmit={handleSave}
      />
    </div>
  );
}
