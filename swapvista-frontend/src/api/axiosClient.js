import axios from "axios";

export const API_BASE_URL =
  process.env.REACT_APP_API_BASE_URL || "http://localhost:8080";

export const getProductImageUrl = (imageName) =>
  `${API_BASE_URL}/api/product/${imageName}`;

const getActiveToken = () =>
  sessionStorage.getItem("admin-jwtToken") ||
  sessionStorage.getItem("customer-jwtToken");

const getActiveRefreshToken = () =>
  sessionStorage.getItem("admin-refreshToken") ||
  sessionStorage.getItem("customer-refreshToken");

const storeRefreshedSession = (data) => {
  if (!data?.jwtToken || !data?.user?.role) return;
  if (data.user.role === "Admin") {
    sessionStorage.setItem("active-admin", JSON.stringify(data.user));
    sessionStorage.setItem("admin-jwtToken", data.jwtToken);
    if (data.refreshToken) {
      sessionStorage.setItem("admin-refreshToken", data.refreshToken);
    }
  } else {
    sessionStorage.setItem("active-customer", JSON.stringify(data.user));
    sessionStorage.setItem("customer-jwtToken", data.jwtToken);
    if (data.refreshToken) {
      sessionStorage.setItem("customer-refreshToken", data.refreshToken);
    }
  }
};

const clearAuthSession = () => {
  sessionStorage.removeItem("active-admin");
  sessionStorage.removeItem("admin-jwtToken");
  sessionStorage.removeItem("admin-refreshToken");
  sessionStorage.removeItem("active-customer");
  sessionStorage.removeItem("customer-jwtToken");
  sessionStorage.removeItem("customer-refreshToken");
};

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
});

axiosClient.interceptors.request.use((config) => {
  if (!config.headers.Authorization) {
    const token = getActiveToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

let refreshPromise = null;

axiosClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    if (
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry &&
      !originalRequest.url?.includes("/api/user/refresh") &&
      !originalRequest.url?.includes("/api/user/login")
    ) {
      const refreshToken = getActiveRefreshToken();
      if (!refreshToken) {
        return Promise.reject(error);
      }

      originalRequest._retry = true;
      try {
        if (!refreshPromise) {
          refreshPromise = axios
            .post(`${API_BASE_URL}/api/user/refresh`, { refreshToken })
            .finally(() => {
              refreshPromise = null;
            });
        }
        const refreshRes = await refreshPromise;
        if (refreshRes.data?.success && refreshRes.data?.jwtToken) {
          storeRefreshedSession(refreshRes.data);
          originalRequest.headers.Authorization = `Bearer ${refreshRes.data.jwtToken}`;
          return axiosClient(originalRequest);
        }
      } catch (refreshError) {
        clearAuthSession();
        if (window.location.pathname !== "/user/login") {
          window.location.href = "/user/login";
        }
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
