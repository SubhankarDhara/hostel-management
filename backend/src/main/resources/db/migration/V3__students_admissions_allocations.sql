-- V3: Students, Guardians, Documents, Admissions, Room Allocations, Check-in/Check-out

CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    student_code VARCHAR(50) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    gender VARCHAR(20) NOT NULL, -- MALE, FEMALE, OTHER
    date_of_birth DATE,
    email VARCHAR(150),
    phone VARCHAR(30) NOT NULL,
    national_id_number VARCHAR(100),
    institution_name VARCHAR(200),
    course_name VARCHAR(150),
    academic_year VARCHAR(50),
    permanent_address VARCHAR(500),
    photo_url VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE, CHECKED_OUT, SUSPENDED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT uk_students_hostel_code UNIQUE (hostel_id, student_code),
    CONSTRAINT fk_students_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_students_hostel_status ON students(hostel_id, status);
CREATE INDEX idx_students_created_at ON students(created_at);

CREATE TABLE guardians (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    alternate_phone VARCHAR(30),
    email VARCHAR(150),
    occupation VARCHAR(100),
    address VARCHAR(500),
    emergency_contact BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT fk_guardians_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_guardians_student FOREIGN KEY (student_id) REFERENCES students(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_guardians_student ON guardians(student_id);

CREATE TABLE student_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL, -- ID_PROOF, PHOTO, ADMISSION_FORM, MEDICAL, OTHER
    document_number VARCHAR(100),
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    file_size_bytes BIGINT,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by BIGINT NULL,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT fk_sdocs_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_sdocs_student FOREIGN KEY (student_id) REFERENCES students(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_sdocs_student ON student_documents(student_id);

CREATE TABLE admissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    admission_number VARCHAR(50) NOT NULL,
    application_date DATE NOT NULL,
    expected_check_in_date DATE,
    expected_check_out_date DATE,
    actual_check_in_date DATE,
    actual_check_out_date DATE,
    security_deposit DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    monthly_fee DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    agreement_signed BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, RETURNED, CHECKED_IN, CHECKED_OUT, CANCELLED
    remarks VARCHAR(500),
    approved_by BIGINT NULL,
    approved_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT uk_admissions_hostel_num UNIQUE (hostel_id, admission_number),
    CONSTRAINT fk_admissions_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_admissions_student FOREIGN KEY (student_id) REFERENCES students(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_admissions_hostel_status ON admissions(hostel_id, status);
CREATE INDEX idx_admissions_student ON admissions(student_id);
CREATE INDEX idx_admissions_created_at ON admissions(created_at);

CREATE TABLE room_allocations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    admission_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    bed_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, TRANSFERRED, CLOSED, CANCELLED
    active_bed_marker TINYINT GENERATED ALWAYS AS (CASE WHEN status = 'ACTIVE' THEN 1 ELSE NULL END) STORED,
    active_admission_marker TINYINT GENERATED ALWAYS AS (CASE WHEN status = 'ACTIVE' THEN 1 ELSE NULL END) STORED,
    transfer_reason VARCHAR(500),
    previous_allocation_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    CONSTRAINT uk_alloc_active_bed UNIQUE (bed_id, active_bed_marker),
    CONSTRAINT uk_alloc_active_admission UNIQUE (admission_id, active_admission_marker),
    CONSTRAINT fk_alloc_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_alloc_admission FOREIGN KEY (admission_id) REFERENCES admissions(id),
    CONSTRAINT fk_alloc_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_alloc_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT fk_alloc_bed FOREIGN KEY (bed_id) REFERENCES beds(id),
    CONSTRAINT fk_alloc_prev FOREIGN KEY (previous_allocation_id) REFERENCES room_allocations(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_alloc_hostel_status ON room_allocations(hostel_id, status);
CREATE INDEX idx_alloc_student ON room_allocations(student_id);

CREATE TABLE checkin_checkout (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NOT NULL,
    admission_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    allocation_id BIGINT NULL,
    event_type VARCHAR(30) NOT NULL, -- CHECK_IN, CHECK_OUT, TRANSFER_OUT, TRANSFER_IN
    event_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarks VARCHAR(500),
    recorded_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cc_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_cc_admission FOREIGN KEY (admission_id) REFERENCES admissions(id),
    CONSTRAINT fk_cc_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_cc_allocation FOREIGN KEY (allocation_id) REFERENCES room_allocations(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_cc_hostel_student ON checkin_checkout(hostel_id, student_id);
