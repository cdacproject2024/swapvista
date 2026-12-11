import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import axiosClient from "../api/axiosClient";

const AdminDashboard = () => {
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadAnalytics = async () => {
      try {
        const res = await axiosClient.get("/api/admin/analytics");
        setAnalytics(res.data);
      } catch (err) {
        console.error("Failed to fetch admin analytics", err);
      } finally {
        setLoading(false);
      }
    };
    loadAnalytics();
  }, []);

  if (loading) {
    return (
      <div className="container mt-5 text-center text-color">
        <h4>Loading platform analytics...</h4>
      </div>
    );
  }

  if (!analytics) {
    return (
      <div className="container mt-5 text-center text-danger">
        <h5>Unable to load analytics.</h5>
      </div>
    );
  }

  const totalProducts = Object.values(analytics.categoryBreakdown || {}).reduce((a, b) => a + b, 0);

  return (
    <div className="container mt-4 mb-5">
      <div className="card form-card custom-bg shadow-lg p-3">
        <div className="card-header bg-color custom-bg-text text-center mb-4" style={{ borderRadius: "1em" }}>
          <h2 className="mb-0">Platform Analytics Dashboard</h2>
        </div>

        <div className="row g-3 mb-4">
          <div className="col-md-3">
            <div className="card border-color text-center p-3 h-100">
              <small className="text-muted text-uppercase">Total GMV</small>
              <h3 className="text-success fw-bold mt-2">&#8377;{analytics.totalGmv}</h3>
              <small className="text-muted">{analytics.totalOrders} settled orders</small>
            </div>
          </div>
          <div className="col-md-3">
            <div className="card border-color text-center p-3 h-100">
              <small className="text-muted text-uppercase">Active Auctions</small>
              <h3 className="text-primary fw-bold mt-2">{analytics.activeAuctions}</h3>
              <small className="text-muted">Live listings</small>
            </div>
          </div>
          <div className="col-md-3">
            <div className="card border-color text-center p-3 h-100">
              <small className="text-muted text-uppercase">Sold / Unsold</small>
              <h3 className="fw-bold mt-2">
                <span className="text-success">{analytics.soldAuctions}</span>
                {" / "}
                <span className="text-secondary">{analytics.unsoldAuctions}</span>
              </h3>
              <small className="text-muted">Completed auctions</small>
            </div>
          </div>
          <div className="col-md-3">
            <div className="card border-color text-center p-3 h-100">
              <small className="text-muted text-uppercase">Customers &amp; Categories</small>
              <h3 className="fw-bold mt-2">{analytics.totalCustomers}</h3>
              <small className="text-muted">{analytics.totalCategories} categories</small>
            </div>
          </div>
        </div>

        <div className="card border-color p-3 mb-4">
          <h5 className="text-color mb-3">Inventory by Category</h5>
          {Object.keys(analytics.categoryBreakdown || {}).length === 0 ? (
            <p className="text-muted mb-0">No categorized products yet.</p>
          ) : (
            Object.entries(analytics.categoryBreakdown).map(([name, count]) => {
              const pct = totalProducts > 0 ? Math.round((count / totalProducts) * 100) : 0;
              return (
                <div key={name} className="mb-3">
                  <div className="d-flex justify-content-between mb-1">
                    <b>{name}</b>
                    <span>{count} products ({pct}%)</span>
                  </div>
                  <div className="progress" style={{ height: "10px" }}>
                    <div
                      className="progress-bar bg-color"
                      role="progressbar"
                      style={{ width: `${pct}%` }}
                      aria-valuenow={pct}
                      aria-valuemin="0"
                      aria-valuemax="100"
                    />
                  </div>
                </div>
              );
            })
          )}
        </div>

        <div className="d-flex gap-2 justify-content-center">
          <Link to="/admin/order/all" className="btn bg-color custom-bg-text">
            Manage Orders
          </Link>
          <Link to="/admin/product/all" className="btn btn-outline-dark">
            View All Products
          </Link>
          <Link to="/admin/customer/all" className="btn btn-outline-dark">
            View Customers
          </Link>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
