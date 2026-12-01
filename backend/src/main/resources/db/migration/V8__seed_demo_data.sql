-- V8: Comprehensive Demo/Dummy Data Across All HostelHub Tables
-- Default password for all demo users below: ChangeMe@123

-- 1. Hostels
INSERT IGNORE INTO hostels (organization_id, code, name, hostel_type, address, city, state, postal_code, phone, email, facilities, status)
SELECT o.id, 'BH-01', 'North Crest Boys Hostel', 'BOYS', '42 University Road', 'Pune', 'Maharashtra', '411001', '+91 9820011001', 'northcrest@hostelhub.local', 'Wi-Fi, Mess, Study Hall, Laundry, CCTV', 'ACTIVE'
FROM organizations o WHERE o.code = 'HOSTELHUB';

INSERT IGNORE INTO hostels (organization_id, code, name, hostel_type, address, city, state, postal_code, phone, email, facilities, status)
SELECT o.id, 'GH-01', 'Rosewood Girls Hostel', 'GIRLS', '18 Academic Avenue', 'Pune', 'Maharashtra', '411004', '+91 9820011002', 'rosewood@hostelhub.local', 'Wi-Fi, Mess, 24x7 Security, Gym, Reading Room', 'ACTIVE'
FROM organizations o WHERE o.code = 'HOSTELHUB';

INSERT IGNORE INTO hostels (organization_id, code, name, hostel_type, address, city, state, postal_code, phone, email, facilities, status)
SELECT o.id, 'CH-01', 'Horizon Scholars Residency', 'CO_ED', '7 Tech Park Enclave', 'Bengaluru', 'Karnataka', '560001', '+91 9820011003', 'horizon@hostelhub.local', 'AC Rooms, High-Speed Fiber, Cafeteria, Coworking', 'ACTIVE'
FROM organizations o WHERE o.code = 'HOSTELHUB';

-- 2. Hostel Settings
INSERT IGNORE INTO hostel_settings (hostel_id, setting_key, setting_value, description)
SELECT id, 'CURFEW_TIME', '22:30', 'Night entry curfew time' FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO hostel_settings (hostel_id, setting_key, setting_value, description)
SELECT id, 'LATE_FEE_PER_DAY', '50.00', 'Late payment penalty per day' FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO hostel_settings (hostel_id, setting_key, setting_value, description)
SELECT id, 'CURFEW_TIME', '22:00', 'Night entry curfew time' FROM hostels WHERE code = 'GH-01';

-- 3. Demo Users (Password: ChangeMe@123)
INSERT IGNORE INTO users (organization_id, username, email, password_hash, full_name, phone, super_admin, status)
SELECT o.id, v.username, v.email, '$2a$10$210PVn.0ZfGLNTwTwlwtlOPNBVhvclWi7q.maKp8U1Nec5/30zp3e', v.full_name, v.phone, FALSE, 'ACTIVE'
FROM organizations o
JOIN (
    SELECT 'manager.bh' AS username, 'manager.bh@hostelhub.local' AS email, 'Vikram Desai' AS full_name, '+91 9811110001' AS phone
    UNION ALL SELECT 'accountant.1', 'accountant@hostelhub.local', 'Priya Nair', '+91 9811110002'
    UNION ALL SELECT 'warden.gh', 'warden.gh@hostelhub.local', 'Sunita Kulkarni', '+91 9811110003'
    UNION ALL SELECT 'staff.1', 'staff@hostelhub.local', 'Ramesh Yadav', '+91 9811110004'
    UNION ALL SELECT 'aarav.s', 'aarav.s@student.local', 'Aarav Sharma', '+91 9822220001'
    UNION ALL SELECT 'rohan.k', 'rohan.k@student.local', 'Rohan Kapoor', '+91 9822220002'
    UNION ALL SELECT 'ananya.p', 'ananya.p@student.local', 'Ananya Patel', '+91 9822220003'
    UNION ALL SELECT 'meera.r', 'meera.r@student.local', 'Meera Rao', '+91 9822220004'
) v
WHERE o.code = 'HOSTELHUB';

-- 4. User Roles & User Hostel Roles
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'SUPER_ADMIN' WHERE u.username = 'superadmin';
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'HOSTEL_MANAGER' WHERE u.username = 'manager.bh';
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'ACCOUNTANT' WHERE u.username = 'accountant.1';
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'WARDEN' WHERE u.username = 'warden.gh';
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'STAFF' WHERE u.username = 'staff.1';

INSERT IGNORE INTO user_hostel_roles (user_id, hostel_id, role_id, active)
SELECT u.id, h.id, r.id, TRUE FROM users u, hostels h, roles r
WHERE u.username = 'manager.bh' AND h.code = 'BH-01' AND r.code = 'HOSTEL_MANAGER';

INSERT IGNORE INTO user_hostel_roles (user_id, hostel_id, role_id, active)
SELECT u.id, h.id, r.id, TRUE FROM users u, hostels h, roles r
WHERE u.username = 'accountant.1' AND h.code IN ('BH-01', 'GH-01') AND r.code = 'ACCOUNTANT';

INSERT IGNORE INTO user_hostel_roles (user_id, hostel_id, role_id, active)
SELECT u.id, h.id, r.id, TRUE FROM users u, hostels h, roles r
WHERE u.username = 'warden.gh' AND h.code = 'GH-01' AND r.code = 'WARDEN';

INSERT IGNORE INTO user_hostel_roles (user_id, hostel_id, role_id, active)
SELECT u.id, h.id, r.id, TRUE FROM users u, hostels h, roles r
WHERE u.username = 'staff.1' AND h.code = 'BH-01' AND r.code = 'STAFF';

INSERT IGNORE INTO user_hostel_roles (user_id, hostel_id, role_id, active)
SELECT u.id, h.id, r.id, TRUE FROM users u, hostels h, roles r
WHERE u.username IN ('aarav.s', 'rohan.k') AND h.code = 'BH-01' AND r.code = 'STUDENT';

INSERT IGNORE INTO user_hostel_roles (user_id, hostel_id, role_id, active)
SELECT u.id, h.id, r.id, TRUE FROM users u, hostels h, roles r
WHERE u.username IN ('ananya.p', 'meera.r') AND h.code = 'GH-01' AND r.code = 'STUDENT';

-- 5. Sample Refresh Token
INSERT IGNORE INTO refresh_tokens (user_id, token, expires_at, revoked)
SELECT id, 'demo-seed-refresh-token-inactive', DATE_ADD(NOW(), INTERVAL 7 DAY), TRUE FROM users WHERE username = 'superadmin';

-- 6. Buildings
INSERT IGNORE INTO buildings (hostel_id, code, name, total_floors, description, status)
SELECT id, 'BH-BLK-A', 'North Block A', 3, 'Main boys residential wing', 'ACTIVE' FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO buildings (hostel_id, code, name, total_floors, description, status)
SELECT id, 'BH-BLK-B', 'North Block B', 2, 'Senior & postgraduate wing', 'ACTIVE' FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO buildings (hostel_id, code, name, total_floors, description, status)
SELECT id, 'GH-BLK-A', 'Rosewood Wing A', 3, 'Main girls residential wing', 'ACTIVE' FROM hostels WHERE code = 'GH-01';
INSERT IGNORE INTO buildings (hostel_id, code, name, total_floors, description, status)
SELECT id, 'CH-BLK-A', 'Horizon Tower', 4, 'Executive studios and twin suites', 'ACTIVE' FROM hostels WHERE code = 'CH-01';

-- 7. Floors
INSERT IGNORE INTO floors (hostel_id, building_id, floor_number, name, status)
SELECT hostel_id, id, 1, '1st Floor', 'ACTIVE' FROM buildings WHERE code = 'BH-BLK-A';
INSERT IGNORE INTO floors (hostel_id, building_id, floor_number, name, status)
SELECT hostel_id, id, 2, '2nd Floor', 'ACTIVE' FROM buildings WHERE code = 'BH-BLK-A';
INSERT IGNORE INTO floors (hostel_id, building_id, floor_number, name, status)
SELECT hostel_id, id, 1, '1st Floor', 'ACTIVE' FROM buildings WHERE code = 'BH-BLK-B';
INSERT IGNORE INTO floors (hostel_id, building_id, floor_number, name, status)
SELECT hostel_id, id, 1, '1st Floor', 'ACTIVE' FROM buildings WHERE code = 'GH-BLK-A';
INSERT IGNORE INTO floors (hostel_id, building_id, floor_number, name, status)
SELECT hostel_id, id, 1, '1st Floor', 'ACTIVE' FROM buildings WHERE code = 'CH-BLK-A';

-- 8. Rooms
INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, '101', 'DOUBLE', 2, 6500.00, FALSE, TRUE, 'OCCUPIED'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'BH-BLK-A' AND f.floor_number = 1;

INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, '102', 'DOUBLE', 2, 6500.00, FALSE, TRUE, 'AVAILABLE'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'BH-BLK-A' AND f.floor_number = 1;

INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, '201', 'TRIPLE', 3, 5200.00, FALSE, FALSE, 'AVAILABLE'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'BH-BLK-A' AND f.floor_number = 2;

INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, 'B101', 'SINGLE', 1, 9000.00, TRUE, TRUE, 'OCCUPIED'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'BH-BLK-B' AND f.floor_number = 1;

INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, 'G101', 'DOUBLE', 2, 6800.00, TRUE, TRUE, 'AVAILABLE'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'GH-BLK-A' AND f.floor_number = 1;

INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, 'G102', 'DOUBLE', 2, 6800.00, FALSE, TRUE, 'AVAILABLE'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'GH-BLK-A' AND f.floor_number = 1;

INSERT IGNORE INTO rooms (hostel_id, building_id, floor_id, room_number, room_type, capacity, monthly_rent, ac_available, attached_bath, status)
SELECT f.hostel_id, f.building_id, f.id, 'H101', 'DOUBLE', 2, 8500.00, TRUE, TRUE, 'AVAILABLE'
FROM floors f JOIN buildings b ON b.id = f.building_id WHERE b.code = 'CH-BLK-A' AND f.floor_number = 1;

-- 9. Beds
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '101-B1', 'OCCUPIED' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '101';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '101-B2', 'OCCUPIED' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '101';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '102-B1', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '102';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '102-B2', 'MAINTENANCE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '102';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '201-B1', 'OCCUPIED' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '201';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '201-B2', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '201';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, '201-B3', 'RESERVED' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = '201';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'B101-B1', 'OCCUPIED' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'BH-01' AND r.room_number = 'B101';

INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'G101-B1', 'OCCUPIED' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'GH-01' AND r.room_number = 'G101';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'G101-B2', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'GH-01' AND r.room_number = 'G101';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'G102-B1', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'GH-01' AND r.room_number = 'G102';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'G102-B2', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'GH-01' AND r.room_number = 'G102';

INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'H101-B1', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'CH-01' AND r.room_number = 'H101';
INSERT IGNORE INTO beds (hostel_id, room_id, bed_code, status)
SELECT r.hostel_id, r.id, 'H101-B2', 'AVAILABLE' FROM rooms r JOIN hostels h ON h.id = r.hostel_id WHERE h.code = 'CH-01' AND r.room_number = 'H101';

-- 10. Students
INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, u.id, 'STU-101', 'Aarav', 'Sharma', 'MALE', '2004-05-14', 'aarav.s@student.local', '+91 9822220001', 'Pune Institute of Tech', 'B.Tech CSE', '2026-27', '14 MG Road, Jaipur', 'ACTIVE'
FROM hostels h, users u WHERE h.code = 'BH-01' AND u.username = 'aarav.s';

INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, u.id, 'STU-102', 'Rohan', 'Kapoor', 'MALE', '2003-11-22', 'rohan.k@student.local', '+91 9822220002', 'Pune Institute of Tech', 'B.Tech IT', '2026-27', '88 Model Town, Delhi', 'ACTIVE'
FROM hostels h, users u WHERE h.code = 'BH-01' AND u.username = 'rohan.k';

INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, NULL, 'STU-103', 'Kabir', 'Verma', 'MALE', '2004-02-09', 'kabir.v@student.local', '+91 9822220005', 'Fergusson College', 'M.Sc Data Science', '2026-27', '21 Civil Lines, Nagpur', 'ACTIVE'
FROM hostels h WHERE h.code = 'BH-01';

INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, NULL, 'STU-104', 'Dev', 'Mehta', 'MALE', '2005-07-18', 'dev.m@student.local', '+91 9822220006', 'COEP Tech', 'B.Tech Mech', '2026-27', '9 Navrangpura, Ahmedabad', 'ACTIVE'
FROM hostels h WHERE h.code = 'BH-01';

INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, NULL, 'STU-105', 'Siddharth', 'Joshi', 'MALE', '2004-09-30', 'sid.j@student.local', '+91 9822220007', 'COEP Tech', 'B.Tech ECE', '2026-27', '56 Kothrud, Pune', 'ACTIVE'
FROM hostels h WHERE h.code = 'BH-01';

INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, u.id, 'STU-201', 'Ananya', 'Patel', 'FEMALE', '2004-08-12', 'ananya.p@student.local', '+91 9822220003', 'Symbiosis Institute', 'MBA Finance', '2026-27', '33 Alkapuri, Vadodara', 'ACTIVE'
FROM hostels h, users u WHERE h.code = 'GH-01' AND u.username = 'ananya.p';

INSERT IGNORE INTO students (hostel_id, user_id, student_code, first_name, last_name, gender, date_of_birth, email, phone, institution_name, course_name, academic_year, permanent_address, status)
SELECT h.id, u.id, 'STU-202', 'Meera', 'Rao', 'FEMALE', '2005-01-25', 'meera.r@student.local', '+91 9822220004', 'Symbiosis Institute', 'BBA', '2026-27', '12 Banjara Hills, Hyderabad', 'ACTIVE'
FROM hostels h, users u WHERE h.code = 'GH-01' AND u.username = 'meera.r';

-- 11. Guardians
INSERT IGNORE INTO guardians (hostel_id, student_id, full_name, relationship, phone, email, occupation, emergency_contact)
SELECT s.hostel_id, s.id, 'Rajesh Sharma', 'Father', '+91 9810001111', 'rajesh.sharma@parent.local', 'Engineer', TRUE
FROM students s WHERE s.student_code = 'STU-101'
AND NOT EXISTS (SELECT 1 FROM guardians g WHERE g.student_id = s.id);

INSERT IGNORE INTO guardians (hostel_id, student_id, full_name, relationship, phone, email, occupation, emergency_contact)
SELECT s.hostel_id, s.id, 'Neha Kapoor', 'Mother', '+91 9810002222', 'neha.kapoor@parent.local', 'Doctor', TRUE
FROM students s WHERE s.student_code = 'STU-102'
AND NOT EXISTS (SELECT 1 FROM guardians g WHERE g.student_id = s.id);

INSERT IGNORE INTO guardians (hostel_id, student_id, full_name, relationship, phone, email, occupation, emergency_contact)
SELECT s.hostel_id, s.id, 'Suresh Patel', 'Father', '+91 9810003333', 'suresh.patel@parent.local', 'Business', TRUE
FROM students s WHERE s.student_code = 'STU-201'
AND NOT EXISTS (SELECT 1 FROM guardians g WHERE g.student_id = s.id);

-- 12. Student Documents
INSERT IGNORE INTO student_documents (hostel_id, student_id, document_type, document_number, file_name, file_path, content_type, file_size_bytes, verified, verified_at)
SELECT s.hostel_id, s.id, 'ID_PROOF', 'ID-99881122', 'aarav_id.pdf', '/uploads/docs/aarav_id.pdf', 'application/pdf', 245120, TRUE, NOW()
FROM students s WHERE s.student_code = 'STU-101'
AND NOT EXISTS (SELECT 1 FROM student_documents d WHERE d.student_id = s.id);

INSERT IGNORE INTO student_documents (hostel_id, student_id, document_type, document_number, file_name, file_path, content_type, file_size_bytes, verified, verified_at)
SELECT s.hostel_id, s.id, 'ID_PROOF', 'ID-77665544', 'ananya_id.pdf', '/uploads/docs/ananya_id.pdf', 'application/pdf', 198400, TRUE, NOW()
FROM students s WHERE s.student_code = 'STU-201'
AND NOT EXISTS (SELECT 1 FROM student_documents d WHERE d.student_id = s.id);

-- 13. Admissions
INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, actual_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks, approved_at)
SELECT s.hostel_id, s.id, 'ADM-2026-001', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 25 DAY), 10000.00, 6500.00, TRUE, 'CHECKED_IN', 'Checked into 101-B1', NOW()
FROM students s WHERE s.student_code = 'STU-101';

INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, actual_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks, approved_at)
SELECT s.hostel_id, s.id, 'ADM-2026-002', DATE_SUB(CURDATE(), INTERVAL 28 DAY), DATE_SUB(CURDATE(), INTERVAL 22 DAY), DATE_SUB(CURDATE(), INTERVAL 22 DAY), 10000.00, 6500.00, TRUE, 'CHECKED_IN', 'Checked into 101-B2', NOW()
FROM students s WHERE s.student_code = 'STU-102';

INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, actual_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks, approved_at)
SELECT s.hostel_id, s.id, 'ADM-2026-003', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY), 12000.00, 9000.00, TRUE, 'CHECKED_IN', 'Single AC room B101', NOW()
FROM students s WHERE s.student_code = 'STU-103';

INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, actual_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks, approved_at)
SELECT s.hostel_id, s.id, 'ADM-2026-004', DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY), 8000.00, 5200.00, TRUE, 'CHECKED_IN', 'Triple sharing 201-B1', NOW()
FROM students s WHERE s.student_code = 'STU-104';

INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks, approved_at)
SELECT s.hostel_id, s.id, 'ADM-2026-005', DATE_SUB(CURDATE(), INTERVAL 3 DAY), CURDATE(), 10000.00, 6500.00, TRUE, 'APPROVED', 'Ready for bed allocation', NOW()
FROM students s WHERE s.student_code = 'STU-105';

INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, actual_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks, approved_at)
SELECT s.hostel_id, s.id, 'ADM-2026-101', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 15 DAY), 10000.00, 6800.00, TRUE, 'CHECKED_IN', 'Checked into G101-B1', NOW()
FROM students s WHERE s.student_code = 'STU-201';

INSERT IGNORE INTO admissions (hostel_id, student_id, admission_number, application_date, expected_check_in_date, security_deposit, monthly_fee, agreement_signed, status, remarks)
SELECT s.hostel_id, s.id, 'ADM-2026-102', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 10000.00, 6800.00, FALSE, 'PENDING', 'Awaiting document verification'
FROM students s WHERE s.student_code = 'STU-202';

-- 14. Room Allocations (active beds 101-B1, 101-B2, B101-B1, 201-B1, G101-B1)
INSERT IGNORE INTO room_allocations (hostel_id, admission_id, student_id, room_id, bed_id, start_date, status)
SELECT a.hostel_id, a.id, a.student_id, b.room_id, b.id, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 'ACTIVE'
FROM admissions a JOIN beds b ON b.bed_code = '101-B1' AND b.hostel_id = a.hostel_id
WHERE a.admission_number = 'ADM-2026-001';

INSERT IGNORE INTO room_allocations (hostel_id, admission_id, student_id, room_id, bed_id, start_date, status)
SELECT a.hostel_id, a.id, a.student_id, b.room_id, b.id, DATE_SUB(CURDATE(), INTERVAL 22 DAY), 'ACTIVE'
FROM admissions a JOIN beds b ON b.bed_code = '101-B2' AND b.hostel_id = a.hostel_id
WHERE a.admission_number = 'ADM-2026-002';

INSERT IGNORE INTO room_allocations (hostel_id, admission_id, student_id, room_id, bed_id, start_date, status)
SELECT a.hostel_id, a.id, a.student_id, b.room_id, b.id, DATE_SUB(CURDATE(), INTERVAL 18 DAY), 'ACTIVE'
FROM admissions a JOIN beds b ON b.bed_code = 'B101-B1' AND b.hostel_id = a.hostel_id
WHERE a.admission_number = 'ADM-2026-003';

INSERT IGNORE INTO room_allocations (hostel_id, admission_id, student_id, room_id, bed_id, start_date, status)
SELECT a.hostel_id, a.id, a.student_id, b.room_id, b.id, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'ACTIVE'
FROM admissions a JOIN beds b ON b.bed_code = '201-B1' AND b.hostel_id = a.hostel_id
WHERE a.admission_number = 'ADM-2026-004';

INSERT IGNORE INTO room_allocations (hostel_id, admission_id, student_id, room_id, bed_id, start_date, status)
SELECT a.hostel_id, a.id, a.student_id, b.room_id, b.id, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 'ACTIVE'
FROM admissions a JOIN beds b ON b.bed_code = 'G101-B1' AND b.hostel_id = a.hostel_id
WHERE a.admission_number = 'ADM-2026-101';

-- 15. Check-in / Check-out Logs
INSERT IGNORE INTO checkin_checkout (hostel_id, admission_id, student_id, allocation_id, event_type, event_timestamp, remarks)
SELECT ra.hostel_id, ra.admission_id, ra.student_id, ra.id, 'CHECK_IN', DATE_SUB(NOW(), INTERVAL 25 DAY), 'Initial room check-in'
FROM room_allocations ra JOIN admissions a ON a.id = ra.admission_id
WHERE a.admission_number = 'ADM-2026-001'
AND NOT EXISTS (SELECT 1 FROM checkin_checkout cc WHERE cc.allocation_id = ra.id);

INSERT IGNORE INTO checkin_checkout (hostel_id, admission_id, student_id, allocation_id, event_type, event_timestamp, remarks)
SELECT ra.hostel_id, ra.admission_id, ra.student_id, ra.id, 'CHECK_IN', DATE_SUB(NOW(), INTERVAL 15 DAY), 'Initial room check-in'
FROM room_allocations ra JOIN admissions a ON a.id = ra.admission_id
WHERE a.admission_number = 'ADM-2026-101'
AND NOT EXISTS (SELECT 1 FROM checkin_checkout cc WHERE cc.allocation_id = ra.id);

-- 16. Fee Types & Fee Structures
INSERT IGNORE INTO fee_types (hostel_id, code, name, category, description, active)
SELECT id, 'RENT', 'Monthly Room Rent', 'RENT', 'Monthly hostel accommodation rent', TRUE FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO fee_types (hostel_id, code, name, category, description, active)
SELECT id, 'MESS', 'Monthly Mess Fee', 'MESS', 'Daily breakfast, lunch, snacks, dinner', TRUE FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO fee_types (hostel_id, code, name, category, description, active)
SELECT id, 'DEP', 'Security Deposit', 'SECURITY_DEPOSIT', 'Refundable security deposit', TRUE FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO fee_types (hostel_id, code, name, category, description, active)
SELECT id, 'RENT', 'Monthly Room Rent', 'RENT', 'Monthly hostel accommodation rent', TRUE FROM hostels WHERE code = 'GH-01';

INSERT IGNORE INTO fee_structures (hostel_id, fee_type_id, room_type, billing_cycle, amount, effective_from, active)
SELECT ft.hostel_id, ft.id, 'DOUBLE', 'MONTHLY', 6500.00, '2026-01-01', TRUE
FROM fee_types ft JOIN hostels h ON h.id = ft.hostel_id
WHERE h.code = 'BH-01' AND ft.code = 'RENT'
AND NOT EXISTS (SELECT 1 FROM fee_structures fs WHERE fs.fee_type_id = ft.id AND fs.room_type = 'DOUBLE');

INSERT IGNORE INTO fee_structures (hostel_id, fee_type_id, room_type, billing_cycle, amount, effective_from, active)
SELECT ft.hostel_id, ft.id, 'SINGLE', 'MONTHLY', 9000.00, '2026-01-01', TRUE
FROM fee_types ft JOIN hostels h ON h.id = ft.hostel_id
WHERE h.code = 'BH-01' AND ft.code = 'RENT'
AND NOT EXISTS (SELECT 1 FROM fee_structures fs WHERE fs.fee_type_id = ft.id AND fs.room_type = 'SINGLE');

-- 17. Student Fees (current month invoices: Paid, Partially Paid, Due)
INSERT IGNORE INTO student_fees (hostel_id, student_id, admission_id, fee_type_id, invoice_number, billing_month, due_date, base_amount, discount_amount, penalty_amount, net_amount, paid_amount, balance_amount, status, remarks)
SELECT s.hostel_id, s.id, a.id, ft.id, 'INV-BH-1001', DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 6500.00, 0.00, 0.00, 6500.00, 6500.00, 0.00, 'PAID', 'Monthly rent paid in full'
FROM students s
JOIN admissions a ON a.student_id = s.id
JOIN fee_types ft ON ft.hostel_id = s.hostel_id AND ft.code = 'RENT'
WHERE s.student_code = 'STU-101';

INSERT IGNORE INTO student_fees (hostel_id, student_id, admission_id, fee_type_id, invoice_number, billing_month, due_date, base_amount, discount_amount, penalty_amount, net_amount, paid_amount, balance_amount, status, remarks)
SELECT s.hostel_id, s.id, a.id, ft.id, 'INV-BH-1002', DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 6500.00, 500.00, 0.00, 6000.00, 3500.00, 2500.00, 'PARTIALLY_PAID', 'Partial UPI payment received'
FROM students s
JOIN admissions a ON a.student_id = s.id
JOIN fee_types ft ON ft.hostel_id = s.hostel_id AND ft.code = 'RENT'
WHERE s.student_code = 'STU-102';

INSERT IGNORE INTO student_fees (hostel_id, student_id, admission_id, fee_type_id, invoice_number, billing_month, due_date, base_amount, discount_amount, penalty_amount, net_amount, paid_amount, balance_amount, status, remarks)
SELECT s.hostel_id, s.id, a.id, ft.id, 'INV-BH-1003', DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 9000.00, 0.00, 0.00, 9000.00, 9000.00, 0.00, 'PAID', 'Single AC rent paid'
FROM students s
JOIN admissions a ON a.student_id = s.id
JOIN fee_types ft ON ft.hostel_id = s.hostel_id AND ft.code = 'RENT'
WHERE s.student_code = 'STU-103';

INSERT IGNORE INTO student_fees (hostel_id, student_id, admission_id, fee_type_id, invoice_number, billing_month, due_date, base_amount, discount_amount, penalty_amount, net_amount, paid_amount, balance_amount, status, remarks)
SELECT s.hostel_id, s.id, a.id, ft.id, 'INV-BH-1004', DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 5200.00, 0.00, 0.00, 5200.00, 0.00, 5200.00, 'DUE', 'Pending monthly rent'
FROM students s
JOIN admissions a ON a.student_id = s.id
JOIN fee_types ft ON ft.hostel_id = s.hostel_id AND ft.code = 'RENT'
WHERE s.student_code = 'STU-104';

INSERT IGNORE INTO student_fees (hostel_id, student_id, admission_id, fee_type_id, invoice_number, billing_month, due_date, base_amount, discount_amount, penalty_amount, net_amount, paid_amount, balance_amount, status, remarks)
SELECT s.hostel_id, s.id, a.id, ft.id, 'INV-BH-1005', DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 3200.00, 0.00, 0.00, 3200.00, 0.00, 3200.00, 'DUE', 'Monthly mess charges'
FROM students s
JOIN admissions a ON a.student_id = s.id
JOIN fee_types ft ON ft.hostel_id = s.hostel_id AND ft.code = 'MESS'
WHERE s.student_code = 'STU-101';

INSERT IGNORE INTO student_fees (hostel_id, student_id, admission_id, fee_type_id, invoice_number, billing_month, due_date, base_amount, discount_amount, penalty_amount, net_amount, paid_amount, balance_amount, status, remarks)
SELECT s.hostel_id, s.id, a.id, ft.id, 'INV-GH-2001', DATE_FORMAT(CURDATE(), '%Y-%m'), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 6800.00, 0.00, 0.00, 6800.00, 6800.00, 0.00, 'PAID', 'Girls hostel rent paid'
FROM students s
JOIN admissions a ON a.student_id = s.id
JOIN fee_types ft ON ft.hostel_id = s.hostel_id AND ft.code = 'RENT'
WHERE s.student_code = 'STU-201';

-- 18. Payments, Payment Transactions & Refunds (current month timestamps for Dashboard KPIs)
INSERT IGNORE INTO payments (hostel_id, student_id, student_fee_id, receipt_number, amount, payment_method, transaction_reference, payment_date, status, remarks)
SELECT sf.hostel_id, sf.student_id, sf.id, 'RCPT-BH-9001', 6500.00, 'UPI', 'UTR412098771', NOW(), 'POSTED', 'Full monthly rent'
FROM student_fees sf WHERE sf.invoice_number = 'INV-BH-1001';

INSERT IGNORE INTO payments (hostel_id, student_id, student_fee_id, receipt_number, amount, payment_method, transaction_reference, payment_date, status, remarks)
SELECT sf.hostel_id, sf.student_id, sf.id, 'RCPT-BH-9002', 3500.00, 'BANK_TRANSFER', 'NEFT88210044', NOW(), 'POSTED', 'Partial payment'
FROM student_fees sf WHERE sf.invoice_number = 'INV-BH-1002';

INSERT IGNORE INTO payments (hostel_id, student_id, student_fee_id, receipt_number, amount, payment_method, transaction_reference, payment_date, status, remarks)
SELECT sf.hostel_id, sf.student_id, sf.id, 'RCPT-BH-9003', 9000.00, 'CARD', 'CARD77190023', NOW(), 'POSTED', 'Single room rent'
FROM student_fees sf WHERE sf.invoice_number = 'INV-BH-1003';

INSERT IGNORE INTO payments (hostel_id, student_id, student_fee_id, receipt_number, amount, payment_method, transaction_reference, payment_date, status, remarks)
SELECT sf.hostel_id, sf.student_id, sf.id, 'RCPT-GH-9101', 6800.00, 'UPI', 'UTR654001122', NOW(), 'POSTED', 'Girls hostel rent'
FROM student_fees sf WHERE sf.invoice_number = 'INV-GH-2001';

INSERT IGNORE INTO payment_transactions (hostel_id, payment_id, transaction_type, amount, gateway_name, gateway_reference, status)
SELECT p.hostel_id, p.id, 'CREDIT', p.amount, 'MANUAL_DESK', p.transaction_reference, 'SUCCESS'
FROM payments p
WHERE NOT EXISTS (SELECT 1 FROM payment_transactions pt WHERE pt.payment_id = p.id);

INSERT IGNORE INTO refunds (hostel_id, student_id, payment_id, refund_number, amount, refund_method, reason, status, refund_date)
SELECT p.hostel_id, p.student_id, p.id, 'RFND-BH-5001', 500.00, 'UPI', 'Scholarship adjustment', 'COMPLETED', NOW()
FROM payments p WHERE p.receipt_number = 'RCPT-BH-9001';

-- 19. Attendance & Leave Applications
INSERT IGNORE INTO student_attendance (hostel_id, student_id, attendance_date, status, remarks)
SELECT hostel_id, id, CURDATE(), 'PRESENT', 'Evening roll call' FROM students WHERE student_code IN ('STU-101', 'STU-102', 'STU-103', 'STU-201');
INSERT IGNORE INTO student_attendance (hostel_id, student_id, attendance_date, status, remarks)
SELECT hostel_id, id, CURDATE(), 'LEAVE', 'Weekend home visit' FROM students WHERE student_code = 'STU-104';

INSERT IGNORE INTO leave_applications (hostel_id, student_id, from_date, to_date, reason, destination_address, emergency_contact, status, reviewed_at)
SELECT hostel_id, id, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'Family function', 'Ahmedabad', '+91 9810004444', 'APPROVED', NOW()
FROM students s WHERE s.student_code = 'STU-104'
AND NOT EXISTS (SELECT 1 FROM leave_applications la WHERE la.student_id = s.id);

-- 20. Mess Menus, Mess Attendance & Grocery Items
INSERT IGNORE INTO meal_menus (hostel_id, menu_date, meal_type, items, special_note)
SELECT id, CURDATE(), 'BREAKFAST', 'Poha, Boiled Eggs, Sprouts, Masala Chai', 'Served 7:30-9:00 AM' FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO meal_menus (hostel_id, menu_date, meal_type, items, special_note)
SELECT id, CURDATE(), 'LUNCH', 'Dal Tadka, Paneer Butter Masala, Jeera Rice, Roti, Salad', 'Served 12:30-2:00 PM' FROM hostels WHERE code = 'BH-01';
INSERT IGNORE INTO meal_menus (hostel_id, menu_date, meal_type, items, special_note)
SELECT id, CURDATE(), 'DINNER', 'Rajma Chawal, Mix Veg, Phulka, Gulab Jamun', 'Special dinner' FROM hostels WHERE code = 'BH-01';

INSERT IGNORE INTO mess_attendance (hostel_id, student_id, meal_date, meal_type, attended, charge_amount)
SELECT hostel_id, id, CURDATE(), 'LUNCH', TRUE, 95.00 FROM students WHERE student_code IN ('STU-101', 'STU-102');

INSERT IGNORE INTO grocery_items (hostel_id, item_name, unit, quantity_on_hand, reorder_level, unit_cost)
SELECT id, 'Basmati Rice', 'KG', 250.00, 50.00, 78.00 FROM hostels WHERE code = 'BH-01'
AND NOT EXISTS (SELECT 1 FROM grocery_items gi WHERE gi.hostel_id = hostels.id AND gi.item_name = 'Basmati Rice');

-- 21. Visitors & Visitor Logs
INSERT IGNORE INTO visitors (hostel_id, full_name, phone, id_type, id_number, relation_to_student)
SELECT id, 'Rajesh Sharma', '+91 9810001111', 'AADHAAR', 'XXXX-4411', 'Father' FROM hostels WHERE code = 'BH-01'
AND NOT EXISTS (SELECT 1 FROM visitors v WHERE v.phone = '+91 9810001111');

INSERT IGNORE INTO visitor_logs (hostel_id, visitor_id, student_id, purpose, entry_time, exit_time, approval_status, remarks)
SELECT v.hostel_id, v.id, s.id, 'Parent visit & luggage drop', DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 1 HOUR), 'APPROVED', 'Verified ID at gate'
FROM visitors v JOIN students s ON s.hostel_id = v.hostel_id AND s.student_code = 'STU-101'
WHERE NOT EXISTS (SELECT 1 FROM visitor_logs vl WHERE vl.visitor_id = v.id);

-- 22. Employees, Employee Attendance & Salary Records
INSERT IGNORE INTO employees (hostel_id, user_id, employee_code, full_name, designation, department, phone, email, join_date, base_salary, status)
SELECT h.id, u.id, 'EMP-001', 'Vikram Desai', 'Hostel Manager', 'Operations', '+91 9811110001', 'manager.bh@hostelhub.local', '2025-01-10', 38000.00, 'ACTIVE'
FROM hostels h, users u WHERE h.code = 'BH-01' AND u.username = 'manager.bh';

INSERT IGNORE INTO employees (hostel_id, user_id, employee_code, full_name, designation, department, phone, email, join_date, base_salary, status)
SELECT h.id, u.id, 'EMP-002', 'Ramesh Yadav', 'Maintenance Technician', 'Maintenance', '+91 9811110004', 'staff@hostelhub.local', '2025-03-01', 22000.00, 'ACTIVE'
FROM hostels h, users u WHERE h.code = 'BH-01' AND u.username = 'staff.1';

INSERT IGNORE INTO employee_attendance (hostel_id, employee_id, attendance_date, status, check_in_time)
SELECT hostel_id, id, CURDATE(), 'PRESENT', '09:00:00' FROM employees WHERE employee_code IN ('EMP-001', 'EMP-002');

INSERT IGNORE INTO salary_records (hostel_id, employee_id, salary_month, basic_amount, allowance_amount, deduction_amount, net_amount, status, paid_at)
SELECT hostel_id, id, DATE_FORMAT(CURDATE(), '%Y-%m'), base_salary, 2000.00, 0.00, base_salary + 2000.00, 'PAID', NOW()
FROM employees WHERE employee_code IN ('EMP-001', 'EMP-002');

-- 23. Complaints & Maintenance Tasks
INSERT IGNORE INTO complaints (hostel_id, student_id, room_id, ticket_number, category, priority, title, description, status, assigned_to_employee_id, expense_amount)
SELECT s.hostel_id, s.id, r.id, 'TKT-BH-101', 'PLUMBING', 'HIGH', 'Bathroom tap leakage', 'Washbasin tap in Room 101 is dripping continuously.', 'IN_PROGRESS', e.id, 350.00
FROM students s
JOIN rooms r ON r.hostel_id = s.hostel_id AND r.room_number = '101'
JOIN employees e ON e.hostel_id = s.hostel_id AND e.employee_code = 'EMP-002'
WHERE s.student_code = 'STU-101';

INSERT IGNORE INTO maintenance_tasks (hostel_id, complaint_id, room_id, assigned_employee_id, title, description, status, estimated_cost, scheduled_date)
SELECT c.hostel_id, c.id, c.room_id, c.assigned_to_employee_id, 'Replace washbasin washer', 'Inspect and replace leaking valve in Room 101', 'IN_PROGRESS', 350.00, CURDATE()
FROM complaints c WHERE c.ticket_number = 'TKT-BH-101'
AND NOT EXISTS (SELECT 1 FROM maintenance_tasks mt WHERE mt.complaint_id = c.id);

-- 24. Notifications, Attachments & Audit Logs
INSERT IGNORE INTO notifications (hostel_id, user_id, title, message, notification_type, is_read)
SELECT h.id, u.id, 'Monthly Rent Invoice Issued', 'Your monthly hostel rent invoice is ready in the Student Portal.', 'FEE_DUE', FALSE
FROM hostels h, users u WHERE h.code = 'BH-01' AND u.username = 'aarav.s'
AND NOT EXISTS (SELECT 1 FROM notifications n WHERE n.user_id = u.id AND n.title = 'Monthly Rent Invoice Issued');

INSERT IGNORE INTO attachments (hostel_id, entity_type, entity_id, file_name, file_path, content_type, file_size_bytes)
SELECT hostel_id, 'COMPLAINT', id, 'tap_photo.jpg', '/uploads/complaints/tap_photo.jpg', 'image/jpeg', 142800
FROM complaints WHERE ticket_number = 'TKT-BH-101'
AND NOT EXISTS (SELECT 1 FROM attachments a WHERE a.entity_type = 'COMPLAINT' AND a.entity_id = complaints.id);

INSERT IGNORE INTO audit_logs (hostel_id, username, module, action, entity_type, summary)
SELECT id, 'superadmin', 'SYSTEM', 'SEED_DEMO', 'Hostel', 'Seeded HostelHub demo dataset across all tables'
FROM hostels WHERE code = 'BH-01'
AND NOT EXISTS (SELECT 1 FROM audit_logs al WHERE al.action = 'SEED_DEMO');
