# AGRICONNECT Database ER Diagram (41 Tables)

```mermaid
erDiagram
  users ||--o{ user_roles : assigned
  users ||--o{ farms : owns
  farms ||--|| farm_locations : locates
  farms ||--o{ products : supplies
  products ||--|| inventory : reserves
  products ||--o{ product_batches : packages
  product_batches ||--o{ product_quality_records : inspects
  product_batches ||--o{ traceability_records : tracks_qr
  warehouses ||--o{ product_batches : stores
  users ||--o{ orders : places
  orders ||--o{ order_items : contains
  orders ||--o{ order_allocations : settles
  orders ||--o{ payments : captures_idempotent
  orders ||--|| invoices : generates
  orders ||--|| delivery_assignments : dispatches
  delivery_assignments ||--o{ delivery_tracking : logs
```
