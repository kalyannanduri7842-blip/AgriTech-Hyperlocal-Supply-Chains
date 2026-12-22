# AGRICONNECT System Architecture

```mermaid
flowchart LR
  SPA[React 18 TypeScript SPA :5192] -->|REST API + JWT| API[Spring Boot API :8104]
  SPA <-->|STOMP /topic/deliveries| WS[Spring WebSocket Broker]
  API --> GEO[Hyperlocal Haversine Geo Engine]
  API --> INV[Transactional Checkout + @Version Inventory]
  API --> PAY[Idempotent Sandbox Payments + Commission]
  API --> TRACE[QR Traceability + Claim Transparency]
  API --> INTEL[Market Intelligence - Labeled Sample Feed]
  API --> DB[(MySQL 8 / H2 Flyway 41-Table Schema)]
```
