import { useCallback, useEffect, useState } from "react";
import { toast, ToastContainer } from "react-toastify";
import axiosClient, { getProductImageUrl } from "../api/axiosClient";

const STATUS_BADGE = {
  "Pending Shipment": "bg-warning text-dark",
  Shipped: "bg-info text-dark",
  Delivered: "bg-success",
};

const MyOrders = () => {
  const user = JSON.parse(sessionStorage.getItem("active-customer"));
  const [activeTab, setActiveTab] = useState("purchases");
  const [purchases, setPurchases] = useState([]);
  const [sales, setSales] = useState([]);

  const loadOrders = useCallback(async () => {
    if (!user?.id) return;
    try {
      const [buyRes, sellRes] = await Promise.all([
        axiosClient.get(`/api/order/fetch/user-wise?userId=${user.id}`),
        axiosClient.get(`/api/order/fetch/seller-wise?sellerId=${user.id}`),
      ]);
      setPurchases(buyRes.data?.orders || []);
      setSales(sellRes.data?.orders || []);
    } catch (err) {
      console.error("Failed to fetch orders", err);
    }
  }, [user?.id]);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  const handleStatusChange = async (orderId, newStatus) => {
    try {
      const res = await axiosClient.put("/api/order/update/status", {
        orderId,
        status: newStatus,
        sellerId: user.id,
      });
      if (res.data?.success) {
        toast.success(res.data.responseMessage, { position: "top-center", autoClose: 1500 });
        loadOrders();
      } else {
        toast.error(res.data?.responseMessage || "Failed to update status");
      }
    } catch (err) {
      toast.error(err.response?.data?.responseMessage || "Failed to update status");
    }
  };

  const downloadInvoice = async (orderId) => {
    try {
      const res = await axiosClient.get(`/api/order/invoice?orderId=${orderId}`, {
        responseType: "blob",
      });
      const url = window.URL.createObjectURL(new Blob([res.data], { type: "application/pdf" }));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `invoice-${orderId}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      toast.error("Failed to download invoice PDF");
    }
  };

  const currentList = activeTab === "purchases" ? purchases : sales;

  return (
    <div className="mt-3">
      <ToastContainer />
      <div className="card form-card ms-2 me-2 mb-5 custom-bg shadow-lg" style={{ minHeight: "36rem" }}>
        <div className="card-header custom-bg-text text-center bg-color" style={{ borderRadius: "1em", height: "50px" }}>
          <h2>My Orders &amp; Fulfillment</h2>
        </div>
        <div className="card-body">
          <ul className="nav nav-tabs mb-3">
            <li className="nav-item">
              <button
                className={`nav-link ${activeTab === "purchases" ? "active fw-bold" : ""}`}
                onClick={() => setActiveTab("purchases")}>
                Won Purchases ({purchases.length})
              </button>
            </li>
            <li className="nav-item">
              <button
                className={`nav-link ${activeTab === "sales" ? "active fw-bold" : ""}`}
                onClick={() => setActiveTab("sales")}>
                Sold Orders ({sales.length})
              </button>
            </li>
          </ul>

          <div className="table-responsive">
            <table className="table table-hover text-color text-center align-middle">
              <thead className="table-bordered border-color bg-color custom-bg-text">
                <tr>
                  <th>Order Id</th>
                  <th>Product</th>
                  <th>Name</th>
                  <th>{activeTab === "purchases" ? "Seller" : "Buyer"}</th>
                  <th>Win Price</th>
                  <th>Order Time</th>
                  <th>Status</th>
                  <th>Invoice</th>
                </tr>
              </thead>
              <tbody>
                {currentList.length === 0 ? (
                  <tr>
                    <td colSpan="8" className="text-muted py-4">
                      No orders in this section yet.
                    </td>
                  </tr>
                ) : (
                  currentList.map((order) => {
                    const statusText = order.status || "Pending Shipment";
                    const counterparty =
                      activeTab === "purchases"
                        ? order.product?.seller?.firstName
                        : order.user?.firstName;
                    return (
                      <tr key={order.id}>
                        <td><b>{order.orderId}</b></td>
                        <td>
                          {order.product?.image1 && (
                            <img
                              src={getProductImageUrl(order.product.image1)}
                              className="img-fluid"
                              alt={order.product?.name}
                              style={{ maxWidth: "70px" }}
                            />
                          )}
                        </td>
                        <td><b>{order.product?.name}</b></td>
                        <td><b>{counterparty || "N/A"}</b></td>
                        <td><b>&#8377;{order.productOffer?.amount}</b></td>
                        <td>{order.orderTime}</td>
                        <td>
                          {activeTab === "sales" ? (
                            <select
                              className="form-select form-select-sm"
                              value={statusText}
                              onChange={(e) => handleStatusChange(order.orderId, e.target.value)}>
                              <option value="Pending Shipment">Pending Shipment</option>
                              <option value="Shipped">Shipped</option>
                              <option value="Delivered">Delivered</option>
                            </select>
                          ) : (
                            <span className={`badge ${STATUS_BADGE[statusText] || "bg-secondary"}`}>
                              {statusText}
                            </span>
                          )}
                        </td>
                        <td>
                          <button
                            className="btn btn-sm bg-color custom-bg-text"
                            onClick={() => downloadInvoice(order.orderId)}>
                            PDF Invoice
                          </button>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};

export default MyOrders;
