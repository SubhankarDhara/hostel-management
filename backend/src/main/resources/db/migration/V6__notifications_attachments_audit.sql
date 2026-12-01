-- V6: Notifications, Attachments, and Audit Logs

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NULL,
    user_id BIGINT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(40) NOT NULL DEFAULT 'NOTICE', -- NOTICE, FEE_DUE, ADMISSION, LEAVE, COMPLAINT, SYSTEM
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT NULL,
    CONSTRAINT fk_notifications_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);

CREATE TABLE attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    file_size_bytes BIGINT,
    uploaded_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attachments_hostel FOREIGN KEY (hostel_id) REFERENCES hostels(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_attachments_entity ON attachments(entity_type, entity_id);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostel_id BIGINT NULL,
    user_id BIGINT NULL,
    username VARCHAR(100),
    module VARCHAR(60) NOT NULL,
    action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(60),
    entity_id BIGINT NULL,
    summary VARCHAR(500),
    ip_address VARCHAR(60),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_hostel_created ON audit_logs(hostel_id, created_at);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
