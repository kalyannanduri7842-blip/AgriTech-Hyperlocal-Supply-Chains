# AGRICONNECT — Enterprise Smart Agriculture & Hyperlocal Supply Chain Platform

Full-stack **Hyperlocal Agricultural Marketplace, Bulk Wholesale Procurement, Optimistic `@Version` Inventory & Warehouse Ops, Sandbox Idempotent Payments, Real-Time WebSocket Logistics, Farm-to-Customer QR Traceability & Market Intelligence Platform** built with **Java 17+ / Spring Boot 3.4**, **Spring WebSocket**, **Spring Security + JWT**, **MySQL 8 / H2**, and **React 18 + TypeScript + Vite + Tailwind CSS + Material UI + Redux Toolkit + Recharts**.

## Ports & Endpoints
- **Frontend SPA (`5192`):** `http://localhost:5192`
- **Backend REST API (`8104`):** `http://localhost:8104/api/v1`
- **WebSocket / STOMP:** `ws://localhost:8104/ws-agriconnect`
- **Swagger / OpenAPI:** `http://localhost:8104/swagger-ui.html`
- **Database:** Embedded MySQL-mode H2 by default for local run; MySQL `8.0` via `--spring.profiles.active=mysql` or `deployment/docker-compose.yml` (`3314`).

## 6 Role-Based Demo Accounts (Password: `AgriConnect@1234`)
| Role | Email | Key Workflows |
| :--- | :--- | :--- |
| `SUPER_ADMIN` | `superadmin@agriconnect.demo` | Verify farmers, approve listings, commissions, regional analytics & audits |
| `FARMER` | `farmer@agriconnect.demo` | Manage produce listings, harvest batches, sales & settlements |
| `CUSTOMER` | `customer@agriconnect.demo` | Hyperlocal nearby farm search, cart, idempotent checkout & QR traceability |
| `RETAILER_WHOLESALER` | `retailer@agriconnect.demo` | Bulk wholesale procurement, multi-farm sourcing & invoices |
| `DELIVERY_PARTNER` | `delivery@agriconnect.demo` | Pickup dispatch, route transitions, proof of delivery & earnings |
| `WAREHOUSE_MANAGER` | `warehouse@agriconnect.demo` | Cold-storage stock-in/out, batch tracking, low-stock alerts & transfers |

## Quick Start
```bash
cd backend && mvn test && mvn spring-boot:run
cd frontend && npm install && npm test && npm run dev
```

## Docker Compose
```bash
docker compose -f deployment/docker-compose.yml up --build
```
