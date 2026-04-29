-- ============================================================
-- DUMMY DATA SEED FILE
-- Run this in pgAdmin Query Tool on creditbureaudb
-- ============================================================

-- CUSTOMERS
INSERT INTO public.customer (email, first_name, last_name, phone, date_of_birth, address, city, state, zip_code, pan, aadhaar, status) VALUES
('rahul.sharma@example.com',  'Rahul',   'Sharma',  '9876543210', '1990-03-15', '12 MG Road',       'Mumbai',    'Maharashtra', '400001', 'ABCDE1234F', '123456789012', 'ACTIVE'),
('priya.mehta@example.com',   'Priya',   'Mehta',   '9123456780', '1985-07-22', '45 Park Street',   'Delhi',     'Delhi',       '110001', 'FGHIJ5678K', '234567890123', 'ACTIVE'),
('amit.verma@example.com',    'Amit',    'Verma',   '9988776655', '1992-11-08', '78 Brigade Road',  'Bangalore', 'Karnataka',   '560001', 'KLMNO9012L', '345678901234', 'ACTIVE'),
('sneha.patel@example.com',   'Sneha',   'Patel',   '9871234560', '1988-05-30', '23 CG Road',       'Ahmedabad', 'Gujarat',     '380001', 'PQRST3456M', '456789012345', 'ACTIVE'),
('vikram.nair@example.com',   'Vikram',  'Nair',    '9765432109', '1995-01-17', '56 Anna Salai',    'Chennai',   'Tamil Nadu',  '600001', 'UVWXY7890N', '567890123456', 'SUSPENDED'),
('deepa.joshi@example.com',   'Deepa',   'Joshi',   '9654321098', '1983-09-25', '34 Banjara Hills', 'Hyderabad', 'Telangana',   '500034', 'ABCDE2345O', '678901234567', 'ACTIVE'),
('rohan.gupta@example.com',   'Rohan',   'Gupta',   '9543210987', '1997-12-03', '89 Salt Lake',     'Kolkata',   'West Bengal', '700091', 'FGHIJ6789P', '789012345678', 'ACTIVE'),
('anita.singh@example.com',   'Anita',   'Singh',   '9432109876', '1991-04-14', '67 Civil Lines',   'Jaipur',    'Rajasthan',   '302006', 'KLMNO0123Q', '890123456789', 'INACTIVE')
ON CONFLICT DO NOTHING;

-- CREDIT PROFILES
INSERT INTO public.credit_profile (customer_id, current_score, category, total_loans_active, total_outstanding_debt, payment_history_months, debt_to_income_ratio) VALUES
(1, 820, 'EXCELLENT', 1, 50000.00,  60, 0.15),
(2, 710, 'GOOD',      2, 120000.00, 48, 0.28),
(3, 650, 'FAIR',      3, 200000.00, 36, 0.42),
(4, 780, 'EXCELLENT', 1, 30000.00,  72, 0.10),
(5, 520, 'POOR',      4, 350000.00, 24, 0.65),
(6, 690, 'GOOD',      2, 90000.00,  54, 0.32),
(7, 750, 'EXCELLENT', 1, 45000.00,  42, 0.18),
(8, 580, 'FAIR',      3, 180000.00, 30, 0.50)
ON CONFLICT DO NOTHING;

-- CREDIT HISTORY
INSERT INTO public.credit_history (customer_id, score_at_time, category_at_time, change_reason) VALUES
(1, 790, 'EXCELLENT', 'Initial score calculation'),
(1, 810, 'EXCELLENT', 'Loan repayment on time'),
(1, 820, 'EXCELLENT', 'Debt reduced'),
(2, 680, 'GOOD',      'Initial score calculation'),
(2, 700, 'GOOD',      'Payment history improved'),
(2, 710, 'GOOD',      'Credit utilization reduced'),
(3, 620, 'FAIR',      'Initial score calculation'),
(3, 640, 'FAIR',      'New loan added'),
(3, 650, 'FAIR',      'Partial debt repayment'),
(4, 760, 'EXCELLENT', 'Initial score calculation'),
(4, 775, 'EXCELLENT', 'Consistent payments'),
(4, 780, 'EXCELLENT', 'Debt cleared'),
(5, 560, 'POOR',      'Initial score calculation'),
(5, 530, 'POOR',      'Missed payment'),
(5, 520, 'POOR',      'High debt utilization'),
(6, 670, 'GOOD',      'Initial score calculation'),
(6, 685, 'GOOD',      'Loan repayment'),
(6, 690, 'GOOD',      'Improved payment history'),
(7, 730, 'EXCELLENT', 'Initial score calculation'),
(7, 745, 'EXCELLENT', 'Debt reduced'),
(7, 750, 'EXCELLENT', 'Consistent payments'),
(8, 560, 'POOR',      'Initial score calculation'),
(8, 570, 'FAIR',      'Partial repayment'),
(8, 580, 'FAIR',      'New payment record')
ON CONFLICT DO NOTHING;

-- LOAN ELIGIBILITY
INSERT INTO public.loan_eligibility (customer_id, status, decision, reason, recommended_loan_amount, recommended_interest_rate) VALUES
(1, 'APPROVED',     'Loan Approved',    'Excellent credit score. Low debt-to-income ratio.',          1000000.00, 8.50),
(2, 'APPROVED',     'Loan Approved',    'Good credit score. Stable payment history.',                  500000.00, 10.50),
(3, 'UNDER_REVIEW', 'Under Review',     'Fair credit score. Moderate debt levels require review.',     250000.00, 13.00),
(4, 'APPROVED',     'Loan Approved',    'Excellent credit score. Minimal outstanding debt.',          1000000.00, 8.00),
(5, 'REJECTED',     'Loan Rejected',    'Poor credit score. High debt-to-income ratio.',                    0.00, 0.00),
(6, 'APPROVED',     'Loan Approved',    'Good credit score. Acceptable debt levels.',                  500000.00, 11.00),
(7, 'APPROVED',     'Loan Approved',    'Excellent credit score. Strong payment history.',            1000000.00, 8.50),
(8, 'UNDER_REVIEW', 'Under Review',     'Fair credit score. High outstanding debt needs review.',      250000.00, 14.00)
ON CONFLICT DO NOTHING;

-- CREDIT REPORTS
INSERT INTO public.credit_report (customer_id, report_content, credit_score, eligibility_status) VALUES
(1, 'Credit Report for Rahul Sharma. Score: 820 (EXCELLENT). Active Loans: 1. Outstanding Debt: 50000. Eligibility: APPROVED.',    820, 'APPROVED'),
(2, 'Credit Report for Priya Mehta. Score: 710 (GOOD). Active Loans: 2. Outstanding Debt: 120000. Eligibility: APPROVED.',         710, 'APPROVED'),
(3, 'Credit Report for Amit Verma. Score: 650 (FAIR). Active Loans: 3. Outstanding Debt: 200000. Eligibility: UNDER_REVIEW.',      650, 'UNDER_REVIEW'),
(4, 'Credit Report for Sneha Patel. Score: 780 (EXCELLENT). Active Loans: 1. Outstanding Debt: 30000. Eligibility: APPROVED.',     780, 'APPROVED'),
(5, 'Credit Report for Vikram Nair. Score: 520 (POOR). Active Loans: 4. Outstanding Debt: 350000. Eligibility: REJECTED.',         520, 'REJECTED'),
(6, 'Credit Report for Deepa Joshi. Score: 690 (GOOD). Active Loans: 2. Outstanding Debt: 90000. Eligibility: APPROVED.',          690, 'APPROVED'),
(7, 'Credit Report for Rohan Gupta. Score: 750 (EXCELLENT). Active Loans: 1. Outstanding Debt: 45000. Eligibility: APPROVED.',     750, 'APPROVED'),
(8, 'Credit Report for Anita Singh. Score: 580 (FAIR). Active Loans: 3. Outstanding Debt: 180000. Eligibility: UNDER_REVIEW.',     580, 'UNDER_REVIEW')
ON CONFLICT DO NOTHING;

-- REPORT HISTORY
INSERT INTO public.report_history (customer_id, report_id, version) VALUES
(1, 1, 1), (2, 2, 1), (3, 3, 1), (4, 4, 1),
(5, 5, 1), (6, 6, 1), (7, 7, 1), (8, 8, 1)
ON CONFLICT DO NOTHING;
