import { useEffect, useRef, useState } from "react";

const PAGE_SIZES = [5, 10, 25, 50, 100];
const initialFilters = {
  minPrice: "",
  maxPrice: "",
  minBedrooms: "",
  city: "",
  keyword: "",
};

const currency = new Intl.NumberFormat("en-US", {
  style: "currency",
  currency: "USD",
  maximumFractionDigits: 0,
});

export default function App() {
  const [filters, setFilters] = useState(initialFilters);
  const [listings, setListings] = useState(null);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const request = useRef(null);

  useEffect(() => () => request.current?.abort(), []);

  async function search(event) {
    event.preventDefault();
    request.current?.abort();

    const controller = new AbortController();
    request.current = controller;
    const params = new URLSearchParams();
    for (const [name, value] of Object.entries(filters)) {
      if (value.trim()) {
        params.set(name, value.trim());
      }
    }

    setLoading(true);
    setError("");
    setListings(null);
    setPage(0);

    try {
      const query = params.toString();
      const response = await fetch(`/api/listings${query ? `?${query}` : ""}`, {
        signal: controller.signal,
      });
      if (!response.ok) {
        const errorBody = await response.json();
        throw new Error(
          errorBody.message
            || errorBody.detail
            || `Request failed (${response.status}). Please check the filters and try again.`,
        );
      }

      const results = await response.json();
      if (!Array.isArray(results)) {
        throw new Error("The server returned an unexpected response.");
      }
      setListings([...results].sort((left, right) => right.rankingScore - left.rankingScore));
    } catch (requestError) {
      if (requestError.name !== "AbortError") {
        setError(requestError.message || "Unable to load listings. Please try again.");
      }
    } finally {
      if (!controller.signal.aborted) {
        setLoading(false);
      }
    }
  }

  function updateFilter(event) {
    const { name, value } = event.target;
    setFilters((current) => ({ ...current, [name]: value }));
  }

  const pageCount = listings ? Math.ceil(listings.length / pageSize) : 0;
  const pageListings = listings?.slice(page * pageSize, (page + 1) * pageSize) ?? [];
  const firstResult = page * pageSize + 1;
  const lastResult = Math.min((page + 1) * pageSize, listings?.length ?? 0);

  return (
    <main className="page">
      <header className="page-header">
        <p className="eyebrow">HOME SEARCH</p>
        <h1>Find a listing</h1>
        <p className="intro">Filter available homes by price, bedrooms, location, or description.</p>
      </header>

      <form className="filter-panel" onSubmit={search}>
        <div className="filters">
          <label>
            Minimum price
            <input
              type="number"
              name="minPrice"
              min="0.01"
              step="any"
              value={filters.minPrice}
              onChange={updateFilter}
              placeholder="No minimum"
            />
          </label>
          <label>
            Maximum price
            <input
              type="number"
              name="maxPrice"
              min="0.01"
              step="any"
              value={filters.maxPrice}
              onChange={updateFilter}
              placeholder="No maximum"
            />
          </label>
          <label>
            Minimum bedrooms
            <input
              type="number"
              name="minBedrooms"
              min="1"
              step="1"
              value={filters.minBedrooms}
              onChange={updateFilter}
              placeholder="Any"
            />
          </label>
          <label>
            City
            <input
              type="text"
              name="city"
              value={filters.city}
              onChange={updateFilter}
              placeholder="Any city"
            />
          </label>
          <label className="keyword-field">
            Description keyword
            <input
              type="text"
              name="keyword"
              value={filters.keyword}
              onChange={updateFilter}
              placeholder="e.g. fenced yard"
            />
          </label>
          <label className="page-size-field">
            Page size
            <select
              value={pageSize}
              onChange={(event) => {
                setPageSize(Number(event.target.value));
                setPage(0);
              }}
            >
              {PAGE_SIZES.map((size) => (
                <option key={size} value={size}>{size}</option>
              ))}
            </select>
          </label>
        </div>
        <button className="search-button" type="submit" disabled={loading}>
          {loading ? "Searching..." : "Search listings"}
        </button>
      </form>

      <section className="results" aria-live="polite">
        {error && <p className="message error-message" role="alert">{error}</p>}
        {listings && listings.length === 0 && (
          <p className="message empty-message">No listing match the criteria</p>
        )}
        {listings && listings.length > 0 && (
          <>
            <div className="results-heading">
              <h2>Search results</h2>
              <p>{listings.length} {listings.length === 1 ? "listing" : "listings"} found</p>
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th scope="col">Address</th>
                    <th scope="col">City</th>
                    <th scope="col">Price</th>
                    <th scope="col">Listed date</th>
                    <th scope="col">Beds</th>
                    <th scope="col">Baths</th>
                    <th scope="col">Description</th>
                  </tr>
                </thead>
                <tbody>
                  {pageListings.map((listing) => (
                    <tr key={listing.id}>
                      <td>{listing.address}</td>
                      <td>{listing.city}</td>
                      <td className="price">{currency.format(Number(listing.price))}</td>
                      <td>{listing.listedDate}</td>
                      <td>{listing.bedrooms}</td>
                      <td>{listing.bathrooms}</td>
                      <td className="description">{listing.description}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {listings.length > 0 && (
              <nav className="pagination" aria-label="Listing pages">
                <button
                  type="button"
                  onClick={() => setPage((current) => Math.max(0, current - 1))}
                  disabled={pageCount <= 1 || page === 0}
                >
                  Previous
                </button>
                <span>Showing {firstResult}–{lastResult} of {listings.length}</span>
                <button
                  type="button"
                  onClick={() => setPage((current) => Math.min(pageCount - 1, current + 1))}
                  disabled={pageCount <= 1 || page === pageCount - 1}
                >
                  Next
                </button>
              </nav>
            )}
          </>
        )}
      </section>
    </main>
  );
}
