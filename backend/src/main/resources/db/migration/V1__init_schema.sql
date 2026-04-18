CREATE TABLE loan_application (
    id UUID PRIMARY KEY,
    first_name VARCHAR(32) NOT NULL,
    last_name VARCHAR(32) NOT NULL,
    personal_code VARCHAR(16) NOT NULL,
    loan_period_months INTEGER NOT NULL CHECK (loan_period_months >= 6 AND loan_period_months <= 360),
    interest_margin NUMERIC(8,3) NOT NULL CHECK (interest_margin >= 0),
    base_interest_rate NUMERIC(8,3) NOT NULL,
    loan_amount NUMERIC(14,2) NOT NULL CHECK (loan_amount >= 5000),
    status VARCHAR(16) NOT NULL,
    rejection_reason VARCHAR(64),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE payment_schedule_item (
    id BIGSERIAL PRIMARY KEY,
    loan_application_id UUID NOT NULL REFERENCES loan_application(id),
    installment_number INTEGER NOT NULL,
    payment_date DATE NOT NULL,
    payment_amount NUMERIC(14,2) NOT NULL,
    principal_amount NUMERIC(14,2) NOT NULL,
    interest_amount NUMERIC(14,2) NOT NULL,
    remaining_balance NUMERIC(14,2) NOT NULL
);
