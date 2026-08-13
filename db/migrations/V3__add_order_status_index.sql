-- V3: support order-status filtering (admin/seller dashboards)
CREATE INDEX idx_orders_status ON orders(status);