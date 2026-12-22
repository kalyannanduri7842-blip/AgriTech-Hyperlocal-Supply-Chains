-- AGRICONNECT Enterprise Smart Agriculture & Hyperlocal Supply Chain Schema (41 Tables)

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_ac_users_email ON users(email);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ac_ur_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_ac_ur_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE farmer_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    farm_business_name VARCHAR(140) NOT NULL,
    farm_size_acres DOUBLE NOT NULL DEFAULT 5.0,
    farming_practices VARCHAR(255),
    verified_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    rating_avg DOUBLE NOT NULL DEFAULT 4.8,
    payout_account_mask VARCHAR(40),
    CONSTRAINT fk_fp_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE customer_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    city VARCHAR(80),
    preferred_radius_km INT NOT NULL DEFAULT 30,
    CONSTRAINT fk_cp_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE retailer_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    business_name VARCHAR(160) NOT NULL,
    gst_license VARCHAR(50),
    min_bulk_tier VARCHAR(40) DEFAULT 'WHOLESALE_STANDARD',
    CONSTRAINT fk_rp_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE delivery_partners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    vehicle_type VARCHAR(60) NOT NULL,
    vehicle_number VARCHAR(40) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT TRUE,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    total_earnings DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_dp_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE warehouse_managers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    employee_code VARCHAR(40) NOT NULL UNIQUE,
    assigned_region VARCHAR(80),
    CONSTRAINT fk_wm_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE farms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_user_id BIGINT NOT NULL,
    farm_name VARCHAR(140) NOT NULL,
    district VARCHAR(80) NOT NULL,
    state_name VARCHAR(80) NOT NULL,
    organic_certified_claim BOOLEAN NOT NULL DEFAULT FALSE,
    verification_note VARCHAR(255) NOT NULL DEFAULT 'Self-declared by farmer pending field audit',
    CONSTRAINT fk_farms_user FOREIGN KEY (farmer_user_id) REFERENCES users(id)
);

CREATE TABLE farm_locations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farm_id BIGINT NOT NULL UNIQUE,
    approx_zone VARCHAR(120) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    CONSTRAINT fk_fl_farm FOREIGN KEY (farm_id) REFERENCES farms(id)
);

CREATE TABLE addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    label VARCHAR(60) NOT NULL,
    city VARCHAR(80) NOT NULL,
    state_name VARCHAR(80) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    CONSTRAINT fk_addr_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE service_areas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    region_name VARCHAR(100) NOT NULL,
    center_lat DOUBLE NOT NULL,
    center_lng DOUBLE NOT NULL,
    radius_km INT NOT NULL DEFAULT 50,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE product_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_user_id BIGINT NOT NULL,
    farm_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(512),
    unit_name VARCHAR(30) NOT NULL DEFAULT 'kg',
    retail_price DECIMAL(10,2) NOT NULL,
    wholesale_price DECIMAL(10,2) NOT NULL,
    min_order_qty INT NOT NULL DEFAULT 1,
    min_wholesale_qty INT NOT NULL DEFAULT 20,
    quality_grade VARCHAR(30) NOT NULL DEFAULT 'GRADE_A',
    organic_flag BOOLEAN NOT NULL DEFAULT FALSE,
    harvest_date VARCHAR(20) NOT NULL,
    approved BOOLEAN NOT NULL DEFAULT TRUE,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prod_farmer FOREIGN KEY (farmer_user_id) REFERENCES users(id),
    CONSTRAINT fk_prod_farm FOREIGN KEY (farm_id) REFERENCES farms(id),
    CONSTRAINT fk_prod_cat FOREIGN KEY (category_id) REFERENCES product_categories(id)
);
CREATE INDEX idx_prod_cat_avail ON products(category_id, available);

CREATE TABLE product_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    image_url VARCHAR(512) NOT NULL,
    CONSTRAINT fk_pi_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE warehouses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(140) NOT NULL,
    code VARCHAR(40) NOT NULL UNIQUE,
    city VARCHAR(80) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    capacity_kg INT NOT NULL DEFAULT 50000,
    manager_user_id BIGINT NULL
);

CREATE TABLE product_batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_code VARCHAR(60) NOT NULL UNIQUE,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    harvest_date VARCHAR(20) NOT NULL,
    packaged_date VARCHAR(20) NOT NULL,
    quantity_kg DOUBLE NOT NULL,
    qr_token VARCHAR(128) NOT NULL UNIQUE,
    CONSTRAINT fk_pb_prod FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_pb_wh FOREIGN KEY (warehouse_id) REFERENCES warehouses(id)
);

CREATE TABLE product_quality_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    grade VARCHAR(30) NOT NULL,
    inspection_status VARCHAR(40) NOT NULL DEFAULT 'SELF_DECLARED',
    inspector_notes VARCHAR(255) NOT NULL,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pqr_batch FOREIGN KEY (batch_id) REFERENCES product_batches(id)
);

CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL UNIQUE,
    available_qty INT NOT NULL,
    reserved_qty INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 25,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_inv_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE warehouse_stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity_kg DOUBLE NOT NULL,
    CONSTRAINT fk_ws_wh FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_ws_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE inventory_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    movement_type VARCHAR(30) NOT NULL,
    quantity_delta DOUBLE NOT NULL,
    reference_note VARCHAR(255) NOT NULL,
    moved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_ci_cart FOREIGN KEY (cart_id) REFERENCES carts(id),
    CONSTRAINT fk_ci_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    buyer_user_id BIGINT NOT NULL,
    order_type VARCHAR(30) NOT NULL DEFAULT 'RETAIL',
    status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    subtotal_amount DECIMAL(12,2) NOT NULL,
    commission_amount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    delivery_city VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ord_buyer FOREIGN KEY (buyer_user_id) REFERENCES users(id)
);
CREATE INDEX idx_orders_buyer ON orders(buyer_user_id);

CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    farmer_user_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    line_total DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_oi_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE order_allocations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    farmer_user_id BIGINT NOT NULL,
    warehouse_id BIGINT NULL,
    allocated_amount DECIMAL(12,2) NOT NULL,
    settlement_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_oa_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    transaction_ref VARCHAR(80) NOT NULL UNIQUE,
    payment_method VARCHAR(40) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pay_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PROCESSED',
    refunded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ref_pay FOREIGN KEY (payment_id) REFERENCES payments(id)
);

CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    total_amount DECIMAL(12,2) NOT NULL,
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE delivery_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    delivery_partner_id BIGINT NULL,
    pickup_warehouse_id BIGINT NULL,
    route_summary VARCHAR(255) NOT NULL,
    transport_cost DECIMAL(10,2) NOT NULL DEFAULT 60.00,
    status VARCHAR(40) NOT NULL DEFAULT 'ASSIGNED',
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_da_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE delivery_tracking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id BIGINT NOT NULL,
    status VARCHAR(40) NOT NULL,
    checkpoint_note VARCHAR(255) NOT NULL,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dt_assign FOREIGN KEY (assignment_id) REFERENCES delivery_assignments(id)
);

CREATE TABLE delivery_proofs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id BIGINT NOT NULL UNIQUE,
    recipient_name VARCHAR(120) NOT NULL,
    proof_note VARCHAR(255) NOT NULL,
    confirmed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dpr_assign FOREIGN KEY (assignment_id) REFERENCES delivery_assignments(id)
);

CREATE TABLE traceability_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    qr_token VARCHAR(128) NOT NULL UNIQUE,
    batch_id BIGINT NOT NULL,
    order_id BIGINT NULL,
    journey_summary VARCHAR(512) NOT NULL,
    verification_disclaimer VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE market_data_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL UNIQUE,
    is_live_api BOOLEAN NOT NULL DEFAULT FALSE,
    disclaimer VARCHAR(255) NOT NULL
);

CREATE TABLE market_prices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_id BIGINT NOT NULL,
    crop_name VARCHAR(100) NOT NULL,
    mandi_region VARCHAR(100) NOT NULL,
    min_price DECIMAL(10,2) NOT NULL,
    modal_price DECIMAL(10,2) NOT NULL,
    max_price DECIMAL(10,2) NOT NULL,
    unit_label VARCHAR(40) NOT NULL DEFAULT 'INR / Quintal',
    demand_trend VARCHAR(30) NOT NULL DEFAULT 'STABLE',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mp_src FOREIGN KEY (source_id) REFERENCES market_data_sources(id)
);

CREATE TABLE farmer_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_user_id BIGINT NOT NULL,
    reviewer_user_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment_text VARCHAR(512) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    reviewer_user_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment_text VARCHAR(512) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NULL,
    sender_user_id BIGINT NOT NULL,
    recipient_user_id BIGINT NOT NULL,
    body VARCHAR(1024) NOT NULL,
    sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(512) NOT NULL,
    read_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE complaints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NULL,
    user_id BIGINT NOT NULL,
    subject VARCHAR(160) NOT NULL,
    description VARCHAR(512) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_email VARCHAR(160) NOT NULL,
    action_type VARCHAR(80) NOT NULL,
    details VARCHAR(512) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
