import axiosClient, { API_BASE_URL } from "../api/axiosClient"
import { useState, useEffect } from "react"
import React from "react"

const ViewAllOrders = () => {
  const [orders, setOrders] = useState([])

  const [orderId, setOrderId] = useState("")
  const [tempOrderId, setTempOrderId] = useState("")

  const admin_jwtToken = sessionStorage.getItem("admin-jwtToken")

  useEffect(() => {
    const getAllOrders = async () => {
      let allOrders
      if (orderId) {
        allOrders = await retrieveOrdersById()
      } else {
        allOrders = await retrieveAllorders()
      }

      if (allOrders) {
        setOrders(allOrders.orders)
      }
    }

    getAllOrders()
  }, [orderId])

  const retrieveAllorders = async () => {
    const response = await axiosClient.get(`/api/order/fetch/all`)
    console.log(response.data)
    return response.data
  }

  const retrieveOrdersById = async () => {
    const response = await axiosClient.get(`/api/order/fetch?orderId=` + orderId)
    console.log(response.data)
    return response.data
  }


  const searchOrderById = (e) => {
    e.preventDefault()
    setOrderId(tempOrderId)
  }

  return (
    <div className="mt-3">
      <div
        className="card form-card ms-2 me-2 mb-5 custom-bg shadow-lg"
        style={{
          height: "40rem",
        }}>
        <div
          className="card-header custom-bg-text text-center bg-color"
          style={{
            borderRadius: "1em",
            height: "50px",
          }}>
          <h2>All Orders</h2>
        </div>
        <div
          className="card-body"
          style={{
            overflowY: "auto",
          }}>
          <form class="row g-3">
            <div class="col-auto">
              <input
                type="text"
                class="form-control"
                id="inputPassword2"
                placeholder="Enter Order Id..."
                onChange={(e) => setTempOrderId(e.target.value)}
                value={tempOrderId}
              />
            </div>
            <div class="col-auto">
              <button type="submit" class="btn bg-color custom-bg-text mb-3" onClick={searchOrderById}>
                Search
              </button>
            </div>
          </form>

          <div className="table-responsive">
            <table className="table table-hover text-color text-center">
              <thead className="table-bordered border-color bg-color custom-bg-text">
                <tr>
                  <th scope="col">Order Id</th>
                  <th scope="col">Product</th>
                  <th scope="col">Product Name</th>
                  <th scope="col">Category</th>
                  <th scope="col">Seller</th>
                  <th scope="col">Asking Price</th>
                  <th scope="col">Win Price</th>
                  <th scope="col">Quantity</th>
                  <th scope="col">Customer</th>
                  <th scope="col">Status</th>
                  <th scope="col">Invoice</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => {
                  return (
                    <tr>
                      <td>
                        <b>{order.orderId}</b>
                      </td>
                      <td>
                        <img
                          src={`${API_BASE_URL}/api/product/` + order.product.image1}
                          class="img-fluid"
                          alt="product_pic"
                          style={{
                            maxWidth: "90px",
                          }}
                        />
                      </td>
                      <td>
                        <b>{order.product.name}</b>
                      </td>
                      <td>
                        <b>{order.product.category.name}</b>
                      </td>
                      <td>
                        <b>{order.product.seller.firstName}</b>
                      </td>
                      <td>
                        <b>{order.product.price}</b>
                      </td>
                      <td>
                        <b>{order.productOffer.amount}</b>
                      </td>
                      <td>
                        <b>{order.quantity}</b>
                      </td>
                      <td>
                        <b>{order.user.firstName}</b>
                      </td>
                      <td>
                        <span className="badge bg-info text-dark">
                          {order.status || "Pending Shipment"}
                        </span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm bg-color custom-bg-text"
                          onClick={async () => {
                            const res = await axiosClient.get(`/api/order/invoice?orderId=${order.orderId}`, {
                              responseType: "blob",
                            });
                            const url = window.URL.createObjectURL(new Blob([res.data], { type: "application/pdf" }));
                            const link = document.createElement("a");
                            link.href = url;
                            link.setAttribute("download", `invoice-${order.orderId}.pdf`);
                            document.body.appendChild(link);
                            link.click();
                            link.remove();
                            window.URL.revokeObjectURL(url);
                          }}>
                          PDF
                        </button>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  )
}

export default ViewAllOrders
