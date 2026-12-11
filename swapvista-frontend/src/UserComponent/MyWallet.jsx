import axiosClient from "../api/axiosClient"
import { useState } from "react"
import { ToastContainer, toast } from "react-toastify"
import "react-toastify/dist/ReactToastify.css"
import { useEffect } from "react"

const MyWallet = () => {
  const user = JSON.parse(sessionStorage.getItem("active-customer"))
  const [walletAmount, setWalletAmount] = useState(user.walletAmount)

  const [walletRequest, setWalletRequest] = useState({
    id: user.id,
    wallet: "",
  })

  const [fetchUserWallet, setFetchUserWallet] = useState({})

  walletRequest.userId = user.id

  const handleInput = (e) => {
    setWalletRequest({ ...walletRequest, [e.target.name]: e.target.value })
  }

  useEffect(() => {
    const getMyWallet = async () => {
      const userResponse = await retrieveMyWallet()
      if (userResponse) {
        setFetchUserWallet(userResponse.users[0])
        setWalletAmount(userResponse.users[0].walletAmount)
      }
    }

    getMyWallet()
  }, [])

  const retrieveMyWallet = async () => {
    const response = await axiosClient.get(`/api/user/fetch/user-id?userId=` + user.id)

    return response.data
  }

  const addMoneyInWallet = (e) => {
    e.preventDefault()
    axiosClient
      .put(`/api/user/update/wallet`, walletRequest)
      .then((response) => {
        const res = response.data
        if (res.success) {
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
            window.location.reload(true)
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
      })
      .catch((error) => {
        console.error(error)
        toast.error(error.response?.data?.responseMessage || "Failed to update wallet", {
          position: "top-center",
          autoClose: 1500,
        })
      })
  }

  return (
    <div>
      <div className="mt-2 mb-4 d-flex aligns-items-center justify-content-center">
        <div className="card form-card custom-bg" style={{ width: "25rem" }}>
          <div
            className="card-header bg-color text-center custom-bg-text mb-3"
            style={{
              borderRadius: "1em",
              height: "50px",
            }}>
            <h3>My Wallet</h3>
          </div>
          <h4 className="ms-3 text-color text-center">Wallet Balance: &#8377; {walletAmount}</h4>

          <hr />

          <div
            className="card-header bg-color text-center custom-bg-text"
            style={{
              borderRadius: "1em",
              height: "50px",
            }}>
            <h4 className="card-title">Add Money In Wallet</h4>
          </div>
          <div className="card-body">
            <form>
              <div className="mb-3 text-color">
                <label for="emailId" class="form-label">
                  <b>Amount</b>
                </label>
                <input
                  type="text"
                  className="form-control"
                  name="walletAmount"
                  onChange={handleInput}
                  value={walletRequest.walletAmount}
                  required
                />
              </div>
              <div className="d-flex aligns-items-center justify-content-center mb-2">
                <button type="submit" className="btn bg-color custom-bg-text" onClick={addMoneyInWallet}>
                  Update Wallet
                </button>
                <ToastContainer />
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}

export default MyWallet
