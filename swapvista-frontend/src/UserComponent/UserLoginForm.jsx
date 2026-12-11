import { useState } from "react"
import { ToastContainer, toast } from "react-toastify"
import "react-toastify/dist/ReactToastify.css"
import { API_BASE_URL } from "../api/axiosClient"

const UserLoginForm = () => {
  const [loginRequest, setLoginRequest] = useState({
    emailId: "",
    password: "",
    role: "",
  })

  const handleUserInput = (e) => {
    setLoginRequest({ ...loginRequest, [e.target.name]: e.target.value })
  }

  const performLogin = (payload) => {
    fetch(`${API_BASE_URL}/api/user/login`, {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(payload),
    })
      .then((result) => {
        console.log("result", result)
        result.json().then((res) => {
          if (res.success) {
            console.log("Got the success response")

            if (res.jwtToken !== null) {
              if (res.user.role === "Admin") {
                sessionStorage.setItem("active-admin", JSON.stringify(res.user))
                sessionStorage.setItem("admin-jwtToken", res.jwtToken)
                if (res.refreshToken) {
                  sessionStorage.setItem("admin-refreshToken", res.refreshToken)
                }
              } else if (res.user.role === "Customer") {
                sessionStorage.setItem("active-customer", JSON.stringify(res.user))
                sessionStorage.setItem("customer-jwtToken", res.jwtToken)
                if (res.refreshToken) {
                  sessionStorage.setItem("customer-refreshToken", res.refreshToken)
                }
              }
            }

            if (res.jwtToken !== null) {
              toast.success(res.responseMessage, {
                position: "top-center",
                autoClose: 1000,
                hideProgressBar: false,
                closeOnClick: true,
                pauseOnHover: true,
                draggable: true,
                progress: undefined,
              })
              setTimeout(() => {
                window.location.href = "/home"
              }, 1000)
            } else {
              toast.error(res.responseMessage, {
                position: "top-center",
                autoClose: 1000,
                hideProgressBar: false,
                closeOnClick: true,
                pauseOnHover: true,
                draggable: true,
                progress: undefined,
              })
            }
          } else {
            toast.error(res.responseMessage, {
              position: "top-center",
              autoClose: 1000,
              hideProgressBar: false,
              closeOnClick: true,
              pauseOnHover: true,
              draggable: true,
              progress: undefined,
            })
          }
        })
      })
      .catch((error) => {
        console.error(error)
        toast.error("It seems server is down", {
          position: "top-center",
          autoClose: 1000,
          hideProgressBar: false,
          closeOnClick: true,
          pauseOnHover: true,
          draggable: true,
          progress: undefined,
        })
      })
  }

  const loginAction = (e) => {
    e.preventDefault()
    performLogin(loginRequest)
  }

  const demoLogin = (emailId, password, role) => {
    const payload = { emailId, password, role }
    setLoginRequest(payload)
    performLogin(payload)
  }

  return (
    <div>
      <div className="mt-2 d-flex aligns-items-center justify-content-center">
        <div className="form-card border-color custom-bg" style={{ width: "25rem" }}>
          <div className="container-fluid">
            <div
              className="card-header bg-color custom-bg-text mt-2 d-flex justify-content-center align-items-center"
              style={{
                borderRadius: "1em",
                height: "38px",
              }}>
              <h4 className="card-title">User Login</h4>
            </div>
            <div className="card-body mt-3">
              <form>
                <div class="mb-3 text-color">
                  <label for="role" class="form-label">
                    <b>User Role</b>
                  </label>
                  <select onChange={handleUserInput} className="form-control" name="role">
                    <option value="0">Select Role</option>
                    <option value="Admin"> Admin </option>
                    <option value="Customer"> Customer </option>
                  </select>
                </div>

                <div className="mb-3 text-color">
                  <label for="emailId" class="form-label">
                    <b>Email Id</b>
                  </label>
                  <input
                    type="email"
                    className="form-control"
                    id="emailId"
                    name="emailId"
                    onChange={handleUserInput}
                    value={loginRequest.emailId}
                  />
                </div>
                <div className="mb-3 text-color">
                  <label for="password" className="form-label">
                    <b>Password</b>
                  </label>
                  <input
                    type="password"
                    className="form-control"
                    id="password"
                    name="password"
                    onChange={handleUserInput}
                    value={loginRequest.password}
                    autoComplete="on"
                  />
                </div>
                <div className="d-flex aligns-items-center justify-content-center mb-2">
                  <button type="submit" className="btn bg-color custom-bg-text" onClick={loginAction}>
                    Login
                  </button>
                </div>
                <hr />
                <div className="text-center">
                  <small className="text-muted d-block mb-2">Quick Demo Login (Showcase)</small>
                  <div className="d-flex justify-content-center gap-2 flex-wrap">
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-dark"
                      onClick={() => demoLogin("alex.buyer@demo.com", "123456", "Customer")}>
                      Demo Buyer
                    </button>
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-dark"
                      onClick={() => demoLogin("maya.seller@demo.com", "123456", "Customer")}>
                      Demo Seller
                    </button>
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-secondary"
                      onClick={() => demoLogin("demo.admin@demo.com", "123456", "Admin")}>
                      Demo Admin
                    </button>
                  </div>
                </div>
                <ToastContainer />
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default UserLoginForm
