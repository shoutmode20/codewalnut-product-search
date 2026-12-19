import { useEffect, useRef, useState } from 'react';

const CATEGORIES = ['TOOLS', 'OFFICE', 'ELECTRONICS'];
const DEBOUNCE_MS = 300;

function formatPriceUsd(priceCents) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(priceCents / 100);
}

export default function App() {
  const [queryInput, setQueryInput] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);

  const [data, setData] = useState({ items: [], page: 0, size: 20, total: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const requestSeqRef = useRef(0);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(queryInput);
    }, DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [queryInput]);

  useEffect(() => {
    const seq = ++requestSeqRef.current;
    const controller = new AbortController();

    async function fetchProducts() {
      setLoading(true);
      setError('');

      const params = new URLSearchParams({
        page: String(page),
        size: String(size),
      });
      if (debouncedQuery.trim() !== '') {
        params.set('q', debouncedQuery);
      }
      if (category !== '') {
        params.set('category', category);
      }

      try {
        const res = await fetch(`/api/products/search?${params.toString()}`, {
          signal: controller.signal,
        });
        if (!res.ok) {
          let message = `Search failed (HTTP ${res.status})`;
          try {
            const errBody = await res.json();
            if (errBody?.message) {
              message = errBody.message;
            }
          } catch {
            // ignore non-JSON error bodies
          }
          throw new Error(message);
        }
        const json = await res.json();
        if (seq === requestSeqRef.current) {
          setData(json);
          setLoading(false);
        }
      } catch (err) {
        if (err.name === 'AbortError') {
          return;
        }
        if (seq === requestSeqRef.current) {
          setError(err.message || 'Unable to load products.');
          setLoading(false);
        }
      }
    }

    fetchProducts();
    return () => controller.abort();
  }, [debouncedQuery, category, page, size]);

  const handleQueryChange = (e) => {
    setQueryInput(e.target.value);
    setPage(0);
  };

  const handleCategoryChange = (e) => {
    setCategory(e.target.value);
    setPage(0);
  };

  const handleSizeChange = (e) => {
    setSize(Number(e.target.value));
    setPage(0);
  };

  const hasPrevious = page > 0;
  const hasNext = data.totalPages > 0 && page + 1 < data.totalPages;

  return (
    <main className="container py-4">
      <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4">
        <div>
          <h1 className="h3 mb-1">SearchHub Catalog</h1>
          <p className="text-muted mb-0">Fast prefix search across active inventory</p>
        </div>
      </div>

      <section className="card shadow-sm mb-4" aria-label="Product search filters">
        <div className="card-body">
          <form className="row g-3" onSubmit={(e) => e.preventDefault()}>
            <div className="col-12 col-md-6">
              <label htmlFor="search-query" className="form-label fw-semibold">
                Product name prefix
              </label>
              <input
                id="search-query"
                type="search"
                className="form-control"
                placeholder="e.g. alpha, A+B"
                maxLength={80}
                value={queryInput}
                onChange={handleQueryChange}
              />
            </div>

            <div className="col-12 col-sm-6 col-md-3">
              <label htmlFor="search-category" className="form-label fw-semibold">
                Category
              </label>
              <select
                id="search-category"
                className="form-select"
                value={category}
                onChange={handleCategoryChange}
              >
                <option value="">All categories</option>
                {CATEGORIES.map((cat) => (
                  <option key={cat} value={cat}>
                    {cat}
                  </option>
                ))}
              </select>
            </div>

            <div className="col-12 col-sm-6 col-md-3">
              <label htmlFor="page-size" className="form-label fw-semibold">
                Results per page
              </label>
              <select
                id="page-size"
                className="form-select"
                value={size}
                onChange={handleSizeChange}
              >
                <option value={10}>10</option>
                <option value={20}>20</option>
                <option value={50}>50</option>
              </select>
            </div>
          </form>
        </div>
      </section>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      <section className="card shadow-sm" aria-label="Search results">
        <div className="card-header bg-white d-flex justify-content-between align-items-center py-3">
          <span className="fw-semibold" aria-live="polite">
            {loading ? 'Searching...' : `${data.total.toLocaleString()} matching product${data.total === 1 ? '' : 's'}`}
          </span>
          {data.totalPages > 0 && (
            <span className="text-muted small">
              Page {data.page + 1} of {data.totalPages}
            </span>
          )}
        </div>

        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Name</th>
                <th scope="col">Category</th>
                <th scope="col" className="text-end">Price</th>
              </tr>
            </thead>
            <tbody>
              {loading && data.items.length === 0 ? (
                <tr>
                  <td colSpan={4} className="text-center py-4 text-muted">
                    Loading products...
                  </td>
                </tr>
              ) : data.items.length === 0 ? (
                <tr>
                  <td colSpan={4} className="text-center py-4 text-muted">
                    No matching products found.
                  </td>
                </tr>
              ) : (
                data.items.map((item) => (
                  <tr key={item.id}>
                    <td className="font-monospace small text-muted">{item.id}</td>
                    <td className="fw-medium">{item.name}</td>
                    <td>
                      <span className="badge text-bg-secondary">{item.category}</span>
                    </td>
                    <td className="text-end font-monospace">{formatPriceUsd(item.priceCents)}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="card-footer bg-white d-flex justify-content-between align-items-center">
          <button
            type="button"
            className="btn btn-outline-secondary btn-sm"
            disabled={!hasPrevious || loading}
            onClick={() => setPage((p) => Math.max(0, p - 1))}
          >
            Previous
          </button>
          <button
            type="button"
            className="btn btn-outline-secondary btn-sm"
            disabled={!hasNext || loading}
            onClick={() => setPage((p) => p + 1)}
          >
            Next
          </button>
        </div>
      </section>
    </main>
  );
}

