-- V4: Fee Types, Fee Structures, Student Fees, Payments, Transactions, and Refunds

CREATE TABLE fee_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(40) NOT NULL, -- RENT, MESS, SECURITY_DEPOSIT, ADMISSION, UTILITY, PENALTY, OTHER
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT uk_fee_types_hostel_code UNIQUE (hostel_id, code),
    CONSTRAINT fk_fee_types_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE fee_structures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    fee_type_id BIGINT NOT NULL,
    room_type VARCHAR(30) NULL, -- optional: SINGLE, DOUBLE, TRIPLE, DORMITORY
    billing_cycle VARCHAR(30) NOT NULL DEFAULT 'MONTHLY', -- MONTHLY, ONE_TIME, QUARTERLY, ANNUAL
    amount DECIMAL(12, 2) NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT fk_fs_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_fs_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_fs_hostel_active ON fee_structures(hostel_id, active);

CREATE TABLE student_fees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    admission_id BIGINT NULL,
    fee_type_id BIGINT NOT NULL,
    invoice_number VARCHAR(50) NOT NULL,
    billing_month VARCHAR(7) NULL, -- YYYY-MM
    due_date DATE NOT NULL,
    base_amount DECIMAL(12, 2) NOT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    penalty_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    net_amount DECIMAL(12, 2) NOT NULL,
    paid_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    balance_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DUE', -- DUE, PARTIALLY_PAID, PAID, WAIVED, CANCELLED
    remarks VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT uk_student_fees_invoice UNIQUE (hostel_id, invoice_number),
    CONSTRAINT fk_sf_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_sf_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_sf_admission FOREIGN KEY (admission_id) REFERENCES admissions(id),
    CONSTRAINT fk_sf_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_sf_hostel_status ON student_fees(hostel_id, status);
CREATE INDEX idx_sf_student_status ON student_fees(student_id, status);
CREATE INDEX idx_sf_due_date ON student_fees(due_date);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    student_fee_id BIGINT NOT NULL,
    receipt_number VARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL, -- CASH, BANK_TRANSFER, CARD, UPI, CHEQUE, ONLINE
    transaction_reference VARCHAR(150),
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'POSTED', -- POSTED, REVERSED, REFUNDED
    remarks VARCHAR(500),
    collected_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT uk_payments_receipt UNIQUE (hostel_id, receipt_number),
    CONSTRAINT fk_payments_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_payments_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_payments_sf FOREIGN KEY (student_fee_id) REFERENCES student_fees(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_payments_hostel_date ON payments(hostel_id, payment_date);
CREATE INDEX idx_payments_student ON payments(student_id);

CREATE TABLE payment_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    payment_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL, -- CREDIT, REVERSAL, REFUND
    amount DECIMAL(12, 2) NOT NULL,
    gateway_name VARCHAR(100),
    gateway_reference VARCHAR(150),
    status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    raw_payload TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pt_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_pt_payment FOREIGN KEY (payment_id) REFERENCES payments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    payment_id BIGINT NULL,
    refund_number VARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    refund_method VARCHAR(30) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED', -- PENDING, APPROVED, COMPLETED, REJECTED
    refund_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_refunds_number UNIQUE (hostel_id, refund_number),
    CONSTRAINT fk_refunds_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_refunds_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_refunds_payment FOREIGN KEY (payment_id) REFERENCES payments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
