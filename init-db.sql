-- Create schemas for each service
CREATE SCHEMA IF NOT EXISTS public;

-- Customer Service Tables
CREATE TABLE IF NOT EXISTS public.customer (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    date_of_birth DATE NOT NULL,
    address VARCHAR(500) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(10) NOT NULL,
    pan VARCHAR(20) NOT NULL UNIQUE,
    aadhaar VARCHAR(20) NOT NULL UNIQUE,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    onboarding_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'CLOSED'))
);

CREATE INDEX idx_customer_email ON public.customer(email);
CREATE INDEX idx_customer_pan ON public.customer(pan);
CREATE INDEX idx_customer_aadhaar ON public.customer(aadhaar);

-- Credit Score Service Tables
CREATE TABLE IF NOT EXISTS public.credit_profile (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL UNIQUE,
    current_score INTEGER NOT NULL,
    category VARCHAR(50) NOT NULL,
    total_loans_active INTEGER NOT NULL DEFAULT 0,
    total_outstanding_debt DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    payment_history_months INTEGER NOT NULL DEFAULT 0,
    debt_to_income_ratio DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    profile_created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_score_update_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_category CHECK (category IN ('EXCELLENT', 'GOOD', 'FAIR', 'POOR', 'NO_HISTORY')),
    CONSTRAINT check_score CHECK (current_score >= 300 AND current_score <= 900)
);

CREATE INDEX idx_credit_profile_customer_id ON public.credit_profile(customer_id);
CREATE INDEX idx_credit_profile_category ON public.credit_profile(category);

CREATE TABLE IF NOT EXISTS public.credit_history (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    score_at_time INTEGER NOT NULL,
    category_at_time VARCHAR(50) NOT NULL,
    change_reason VARCHAR(500),
    record_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_history_category CHECK (category_at_time IN ('EXCELLENT', 'GOOD', 'FAIR', 'POOR', 'NO_HISTORY'))
);

CREATE INDEX idx_credit_history_customer_id ON public.credit_history(customer_id);
CREATE INDEX idx_credit_history_record_date ON public.credit_history(record_date);

CREATE TABLE IF NOT EXISTS public.scoring_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(255) NOT NULL,
    rule_description VARCHAR(500),
    weight DECIMAL(5,2),
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Loan Eligibility Service Tables
CREATE TABLE IF NOT EXISTS public.loan_eligibility (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    decision VARCHAR(255) NOT NULL,
    reason VARCHAR(1000),
    recommended_loan_amount DOUBLE PRECISION NOT NULL,
    recommended_interest_rate DOUBLE PRECISION NOT NULL,
    evaluation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_eligibility_status CHECK (status IN ('APPROVED', 'REJECTED', 'UNDER_REVIEW'))
);

CREATE INDEX idx_loan_eligibility_customer_id ON public.loan_eligibility(customer_id);
CREATE INDEX idx_loan_eligibility_status ON public.loan_eligibility(status);

CREATE TABLE IF NOT EXISTS public.eligibility_rules (
    id BIGSERIAL PRIMARY KEY,
    score_min INTEGER NOT NULL,
    score_max INTEGER NOT NULL,
    decision VARCHAR(50) NOT NULL,
    max_loan_amount DOUBLE PRECISION,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Report Service Tables
CREATE TABLE IF NOT EXISTS public.credit_report (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    report_content TEXT,
    credit_score INTEGER NOT NULL,
    eligibility_status VARCHAR(50),
    generated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_credit_report_customer_id ON public.credit_report(customer_id);
CREATE INDEX idx_credit_report_generated_date ON public.credit_report(generated_date);

CREATE TABLE IF NOT EXISTS public.report_history (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    report_id BIGINT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    generated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_report_history_customer_id ON public.report_history(customer_id);

-- Insert sample scoring rules
INSERT INTO public.scoring_rules (rule_name, rule_description, weight) VALUES
('Payment History', 'Weight for payment history in credit score calculation', 35.00),
('Credit Utilization', 'Weight for debt-to-income ratio', 30.00),
('Loan Diversity', 'Weight for number of active loans', 15.00),
('Account Age', 'Weight for account age factor', 20.00)
ON CONFLICT DO NOTHING;

-- Insert sample eligibility rules
INSERT INTO public.eligibility_rules (score_min, score_max, decision, max_loan_amount) VALUES
(750, 900, 'APPROVED', 1000000.00),
(670, 749, 'APPROVED', 500000.00),
(580, 669, 'UNDER_REVIEW', 250000.00),
(300, 579, 'REJECTED', 0.00)
ON CONFLICT DO NOTHING;

-- Grant permissions (if needed)
GRANT ALL PRIVILEGES ON SCHEMA public TO creditbureauuser;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO creditbureauuser;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO creditbureauuser;

