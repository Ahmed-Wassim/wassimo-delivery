CREATE TABLE deliveries (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    restaurant_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    courier_id BIGINT,
    status TEXT NOT NULL DEFAULT 'created' CHECK (status IN ('created', 'claimed', 'picked_up', 'completed')),
    total_cents BIGINT NOT NULL CHECK (total_cents >= 0),
    currency TEXT NOT NULL,
    dropoff_recipient_name TEXT NOT NULL,
    dropoff_phone TEXT NOT NULL,
    dropoff_line1 TEXT NOT NULL,
    dropoff_line2 TEXT,
    dropoff_city TEXT NOT NULL,
    dropoff_notes TEXT,
    dropoff_lat DOUBLE PRECISION,
    dropoff_lng DOUBLE PRECISION,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    claimed_at TIMESTAMPTZ,
    picked_up_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    CONSTRAINT deliveries_courier_status_check CHECK (
        (status = 'created' AND courier_id IS NULL)
        OR (status IN ('claimed', 'picked_up', 'completed') AND courier_id IS NOT NULL)
    )
);

CREATE INDEX idx_deliveries_available ON deliveries (created_at) WHERE status = 'created';
CREATE INDEX idx_deliveries_user_id ON deliveries (user_id);
