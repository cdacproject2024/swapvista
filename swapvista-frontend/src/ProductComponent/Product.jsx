import axiosClient, { API_BASE_URL } from "../api/axiosClient"
import { useParams } from "react-router-dom";
import axios from "axios";
import { useCallback, useEffect, useState } from "react";
import { ToastContainer, toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import ProductCard from "./ProductCard";
import ProductCarousel from "./ProductCarousel";
import ProductOffers from "../ProductOfferComponent/ProductOffers";
//Component for displaying product details
const Product = () => {
  // Destructuring URL parameters (productId and categoryId) using useParams hook
  const { productId, categoryId } = useParams();
// Hook for programmatic navigation
  let navigate = useNavigate();
// Retrieving customer JWT token from session storage
  const customer_jwtToken = sessionStorage.getItem("customer-jwtToken");
 // State variable to hold fetched customer information
  const [fetchedCustomer, setFetchedCustomer] = useState({});
  // Retrieving user information from session storage
  let user = JSON.parse(sessionStorage.getItem("active-customer"));
  // State variable to hold the amount
  const [amount, setAmount] = useState("");
  const [highestBid, setHighestBid] = useState(null);
  const [timeLeft, setTimeLeft] = useState("");
  const [isExpired, setIsExpired] = useState(false);

  // State variable to hold the list of products
  const [products, setProducts] = useState([]);
// State variable to hold product details with default initial state
  const [product, setProduct] = useState({
    seller: {
      firstName: "",
    },
  });

  const retrieveProduct = async () => {
    const response = await axios.get(
      `${API_BASE_URL}/api/product/fetch?productId=` + productId
    );

    return response.data;
  };

  const retrieveCustomer = async (customerId) => {
    const response = await axiosClient.get(
      `/api/user/fetch/user-id?userId=` + customerId
    );

    return response.data;
  };

  useEffect(() => {
    const getCustomer = async () => {
      let retrievedCustomers;
      if (user) {
        retrievedCustomers = await retrieveCustomer(user.id);
      }
      if (retrievedCustomers) {
        setFetchedCustomer(retrievedCustomers.users[0]);
      }
    };

    const getProduct = async () => {
      const retrievedProduct = await retrieveProduct();

      setProduct(retrievedProduct.products[0]);
    };

    const getProductsByCategory = async () => {
      const allProducts = await retrieveProductsByCategory();
      if (allProducts) {
        setProducts(allProducts.products);
      }
    };

    getCustomer();
    getProduct();
    getProductsByCategory();
  }, [productId]);

  const retrieveProductsByCategory = async () => {
    const response = await axios.get(
      `${API_BASE_URL}/api/product/fetch/category-wise?categoryId=` +
        categoryId
    );
    console.log(response.data);
    return response.data;
  };

  const handleLiveBidEvent = useCallback(
    (event) => {
      if (event?.highestBid != null) {
        setHighestBid(event.highestBid);
      }
      if (event && (!user || event.bidderId !== user.id)) {
        toast.info(`New bid placed: ₹${event.amount}`, {
          position: "top-right",
          autoClose: 2500,
        });
      }
    },
    [user]
  );

  useEffect(() => {
    if (!product?.endDate) return;

    const updateCountdown = () => {
      const diff = Number(product.endDate) - Date.now();
      if (diff <= 0) {
        setIsExpired(true);
        setTimeLeft("Auction Ended");
        return;
      }
      setIsExpired(false);
      const days = Math.floor(diff / (1000 * 60 * 60 * 24));
      const hours = Math.floor((diff / (1000 * 60 * 60)) % 24);
      const minutes = Math.floor((diff / (1000 * 60)) % 60);
      const seconds = Math.floor((diff / 1000) % 60);
      const parts = [];
      if (days > 0) parts.push(`${days}d`);
      parts.push(
        `${String(hours).padStart(2, "0")}h`,
        `${String(minutes).padStart(2, "0")}m`,
        `${String(seconds).padStart(2, "0")}s`
      );
      setTimeLeft(parts.join(" "));
    };

    updateCountdown();
    const timer = setInterval(updateCountdown, 1000);
    return () => clearInterval(timer);
  }, [product?.endDate]);

  const saveProductOffer = (amount) => {
    axiosClient
      .post("/api/product/offer/add", {
        amount: amount,
        userId: user.id,
        productId: productId,
      })
      .then((response) => {
        const res = response.data;
        if (res.success) {
          toast.success(res.responseMessage, {
            position: "top-center",
            autoClose: 1500,
          });
        } else {
          toast.error(res.responseMessage, {
            position: "top-center",
            autoClose: 2000,
          });
        }
      })
      .catch((error) => {
        const msg =
          error.response?.data?.responseMessage || "Failed to place bid";
        toast.error(msg, {
          position: "top-center",
          autoClose: 2000,
        });
      });
  };

  const addproductOffer = (e) => {
    e.preventDefault();
    if (user == null) {
      toast.error("Please login as Customer to Bid on any Product!!!", {
        position: "top-center",
        autoClose: 1000,
        hideProgressBar: false,
        closeOnClick: true,
        pauseOnHover: true,
        draggable: true,
        progress: undefined,
      });
    } else if (product.seller.id === user.id) {
      toast.error("You can't Bid on your own Product !!!", {
        position: "top-center",
        autoClose: 1000,
        hideProgressBar: false,
        closeOnClick: true,
        pauseOnHover: true,
        draggable: true,
        progress: undefined,
      });
    } else if (amount > fetchedCustomer.walletAmount) {
      toast.error("Insufficient Funds in your Wallet!!!", {
        position: "top-center",
        autoClose: 1000,
        hideProgressBar: false,
        closeOnClick: true,
        pauseOnHover: true,
        draggable: true,
        progress: undefined,
      });
    } else {
      saveProductOffer(amount);
      setAmount("");
    }
  };

  const sellerProductPage = () => {
    console.log(product.seller.firstName);
    navigate(
      `/product/seller/${product.seller.id}/${product.seller.firstName}`,
      {
        state: product.seller,
      }
    );
  };

  const formatDateFromEpoch = (epochTime) => {
    const date = new Date(Number(epochTime));
    const formattedDate = date.toLocaleString(); // Adjust the format as needed

    return formattedDate;
  };

  return (
    <div className="container-fluid">
      <div class="row">
        <div class="col-sm-3 mt-2 admin">
          <div class="card form-card custom-bg shadow-lg">
            <ProductCarousel
              item={{
                image1: product.image1,
                image2: product.image2,
                image3: product.image3,
              }}
            />
          </div>
        </div>
        <div class="col-sm-6 mt-2">
          <div class="card form-card custom-bg shadow-lg">
            <div
              className="card-header bg-color custom-bg-text "
              style={{
                borderRadius: "1em",
                height: "50px",
              }}
            >
              <h3 class="card-title">{product.name}</h3>
            </div>

            <div class="card-body text-left text-color">
              <div class="text-left mt-3">
                <h3>Description :</h3>
                <h5 class="card-text">{product.description}</h5>
              </div>
            </div>
            <div class="d-flex justify-content-between text-color ms-3 me-3">
              <div class="">
                <h3>Time Remaining:</h3>
                <h4 className={`card-text ${isExpired ? "text-danger" : "text-success"}`}>
                  {timeLeft || formatDateFromEpoch(product.endDate)}
                </h4>
                <small className="text-muted">
                  Ends: {formatDateFromEpoch(product.endDate)}
                </small>
              </div>
              <div class="">
                <div>
                  <h3>Status:</h3>
                </div>
                <h4 class="card-text">{product.status}</h4>
                {highestBid != null && (
                  <small className="fw-bold text-success">
                    Current Highest Bid: &#8377;{highestBid}
                  </small>
                )}
              </div>
            </div>

            <div class="card-body text-left text-color">
              <div class="text-left mt-3">
                <h3>Seller Details:</h3>
              </div>

              <div className="d-flex justify-content-left">
                <h4 class="card-text">
                  <b className="text-color" onClick={sellerProductPage}>
                    Name: {product.seller.firstName + " "}
                  </b>
                </h4>
                <h4 class="card-text ms-4">
                  Contact: {product.seller.emailId + " "}
                </h4>
              </div>
            </div>

            <div class="card-footer custom-bg">
              <div className="d-flex justify-content-between">
                <div className="text-center text-color">
                  <h3>
                    <span>
                      <h4>Asking Price : &#8377;{product.price}</h4>
                    </span>
                  </h3>
                </div>
                <div className="text-color">
                  <p class="ml-2">
                    {(() => {
                      if (product.quantity > 0) {
                        return <b>Stock : {product.quantity}</b>;
                      } else {
                        return (
                          <b className="text-danger">Stock : Out Of Stock!!!</b>
                        );
                      }
                    })()}
                  </p>
                </div>
              </div>
              <div className="d-flex justify-content-center mt-4">
                <div>
                  <form class="row g-3" onSubmit={addproductOffer}>
                    <div class="col-auto">
                      <input
                        type="number"
                        class="form-control"
                        placeholder="Enter Bid Amount..."
                        onChange={(e) => setAmount(e.target.value)}
                        value={amount}
                        required
                      />
                    </div>
                    <div class="col-auto">
                      <input
                        type="submit"
                        className="btn bg-color custom-bg-text mb-3"
                        value={isExpired || product.status !== "Available" ? "Auction Closed" : "BID"}
                        disabled={isExpired || product.status !== "Available"}
                      />
                      <ToastContainer />
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="col-sm-3 mt-2">
          <ProductOffers onBidEvent={handleLiveBidEvent} />
        </div>
      </div>

      <div className="row mt-2">
        <div className="col-md-12">
          <h2>Related Products:</h2>
          <div className="row row-cols-1 row-cols-md-4 g-4">
            {products.map((product) => {
              return <ProductCard item={product} />;
            })}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Product;
