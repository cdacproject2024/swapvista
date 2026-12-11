# SwapVista — Real-Time Online Auction & Bidding Platform

**SwapVista** is a full-stack online auction and bidding marketplace built with **Spring Boot 3 (Java 17)**, **MySQL**, **WebSockets (STOMP)**, and **React 18**.

---

## Architecture Overview

```text
React 18 SPA (Bootstrap, Axios, STOMP/SockJS)
   ├── REST API (JWT Access + Refresh Tokens) ──► Spring Boot 3.2 (Spring Security, JPA, OpenPDF)
   └── WebSocket /ws (/topic/product/{id}/bids) ──► SimpMessagingTemplate
                                                        │
                                                        ▼
                                                     MySQL
```

### Key Capabilities
- **Role-Based JWT Authentication & Refresh Rotation**: Stateless Spring Security with `Admin` and `Customer` (buyer/seller) roles, refresh token rotation (`/api/user/refresh`), and automatic Axios `401` retry.
- **Real-Time Live Bidding**: WebSocket STOMP broadcasts new bids to `/topic/product/{id}/bids` with live highest-bid updates, outbid notifications, and `HH:MM:SS` auction countdown timers.
- **Automated Auction Settlement**: `@Scheduled` settlement engine closes expired auctions atomically per product, selects the highest bid, creates `Orders`, and transfers wallet funds with `@Version` optimistic locking.
- **Server-Side Search, Filtering & Pagination**: `GET /api/product/browse` using Spring Data `JpaSpecificationExecutor` and `Pageable` (keyword search, category, min/max price, sorting by ending soonest / price).
- **Order Fulfillment & PDF Invoices**: Sellers update order status (`Pending Shipment` -> `Shipped` -> `Delivered`), and buyers/sellers/admins download OpenPDF invoices (`/api/order/invoice`).
- **Admin Analytics & Showcase Mode**: Platform GMV, auction status breakdown, category inventory metrics (`/api/admin/analytics`), an idempotent demo data seeder, and one-click Demo Logins.

---

## Tech Stack
- **Backend**: Java 17, Spring Boot 3.2.0, Spring Security, Spring Data JPA, Spring WebSocket (STOMP), MySQL, JJWT (`0.11.5`), OpenPDF (`1.3.8`), SpringDoc OpenAPI (Swagger UI).
- **Frontend**: React 18, React Router v6, Axios, `@stomp/stompjs`, `sockjs-client`, Bootstrap 5, React Toastify.

---

## Local Setup

### 1. Backend (`swapvista-backend`)
Configure environment variables (see `swapvista-backend/.env.example`):
```powershell
cd swapvista-backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
# Optional: $env:STORAGE_PATH="./uploads"
mvn spring-boot:run
```
- API runs at `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 2. Frontend (`swapvista-frontend`)
```powershell
cd swapvista-frontend
npm install
npm start
```
- App runs at `http://localhost:3000`

### 3. Demo Accounts (Seeded Automatically)
| Role | Email | Password | Notes |
| :--- | :--- | :--- | :--- |
| **Admin** | `demo.admin@demo.com` | `123456` | Analytics, categories, users, orders |
| **Customer (Buyer)** | `alex.buyer@demo.com` | `123456` | Pre-funded wallet, active bids |
| **Customer (Seller)** | `maya.seller@demo.com` | `123456` | Pre-seeded active auctions |

*(One-click Demo Login buttons are available directly on `/user/login`.)*

---

## Running Tests
```powershell
cd swapvista-backend
mvn test -Dtest="ProductOfferResourceTest,OrderResourceTest,StorageServiceImplTest"
```
