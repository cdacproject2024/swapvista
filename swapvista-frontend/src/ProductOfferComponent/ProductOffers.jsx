import { useCallback, useEffect, useState } from "react"
import { useParams } from "react-router-dom"
import { Client } from "@stomp/stompjs"
import SockJS from "sockjs-client"
import axiosClient, { API_BASE_URL } from "../api/axiosClient"

const ProductOffers = ({ onBidEvent }) => {
  const [offers, setOffers] = useState([])
  const [wsConnected, setWsConnected] = useState(false)

  const admin = JSON.parse(sessionStorage.getItem("active-admin"))
  const { productId } = useParams()

  const retrieveAllOffers = useCallback(async () => {
    const response = await axiosClient.get(
      `/api/product/offer/fetch/product?productId=${productId}`
    )
    return response.data
  }, [productId])

  const loadOffers = useCallback(async () => {
    try {
      const alloffers = await retrieveAllOffers()
      if (alloffers && Array.isArray(alloffers.offers)) {
        const sorted = [...alloffers.offers].sort((a, b) => b.amount - a.amount)
        setOffers(sorted)
      }
    } catch (err) {
      console.error("Failed to fetch product offers", err)
    }
  }, [retrieveAllOffers])

  useEffect(() => {
    loadOffers()
  }, [loadOffers])

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS(`${API_BASE_URL}/ws`),
      reconnectDelay: 5000,
      onConnect: () => {
        setWsConnected(true)
        client.subscribe(`/topic/product/${productId}/bids`, (message) => {
          try {
            const event = JSON.parse(message.body)
            loadOffers()
            if (onBidEvent) {
              onBidEvent(event)
            }
          } catch (e) {
            console.error("Failed to parse bid event", e)
          }
        })
      },
      onDisconnect: () => setWsConnected(false),
      onStompError: () => setWsConnected(false),
    })

    client.activate()
    return () => {
      client.deactivate()
    }
  }, [productId, loadOffers, onBidEvent])

  return (
    <div
      className="list-group form-card border-color"
      style={{
        height: "31rem",
      }}>
      <div className="list-group-item list-group-item-action bg-color custom-bg-text d-flex justify-content-between align-items-center">
        <b>Product Bids</b>
        <span
          className={`badge ${wsConnected ? "bg-success" : "bg-secondary"}`}
          title={wsConnected ? "Real-time WebSocket connected" : "Connecting..."}>
          {wsConnected ? "LIVE" : "OFFLINE"}
        </span>
      </div>
      <div
        style={{
          overflowY: "auto",
        }}>
        {offers.length === 0 ? (
          <div className="list-group-item text-center text-muted py-4">
            No bids placed yet. Be the first!
          </div>
        ) : (
          offers.map((offer, index) => (
            <div
              key={offer.id || index}
              className="list-group-item list-group-item-action text-color custom-bg d-flex justify-content-between align-items-center">
              <div>
                <b className="text-color1">
                  {(() => {
                    if (offer.product?.status === "Sold" && (offer.status === "Win" || offer.status === "Won")) {
                      return (
                        <div>
                          {admin ? `${offer.user.firstName} ${offer.user.lastName}` : "Winning Bidder"}{" "}
                          <span className="text-success">[WON]</span>
                        </div>
                      )
                    }
                    return <div>Bidder #{offer.user?.id || "Anonymous"}</div>
                  })()}
                </b>
                <p className="mb-0 fw-bold">&#8377; {offer.amount}</p>
              </div>
              {index === 0 && (
                <span className="badge bg-warning text-dark">Highest</span>
              )}
            </div>
          ))
        )}
      </div>
    </div>
  )
}

export default ProductOffers
