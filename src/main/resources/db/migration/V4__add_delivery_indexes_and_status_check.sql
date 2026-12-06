CREATE INDEX idx_deliveries_available ON deliveries (created_at) WHERE status = 'created';
CREATE INDEX idx_deliveries_user_id ON deliveries (user_id);

ALTER TABLE deliveries
    ADD CONSTRAINT deliveries_courier_status_check CHECK (
        (status = 'created' AND courier_id IS NULL)
        OR (status IN ('claimed', 'picked_up', 'completed') AND courier_id IS NOT NULL)
    );
