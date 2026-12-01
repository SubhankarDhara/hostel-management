-- V7: Seed Default Organization, System Roles, and Module Permissions

INSERT INTO organizations (code, name, email, status)
VALUES ('HOSTELHUB', 'HostelHub Organization', 'admin@hostelhub.local', 'ACTIVE');

INSERT INTO roles (code, name, description, system_role) VALUES
('SUPER_ADMIN', 'Super Admin', 'Platform-wide configuration, organization/hostel onboarding, global access management', TRUE),
('HOSTEL_ADMIN', 'Hostel Admin', 'Manage assigned hostels, users, rooms, students, admissions, fees, and reports', TRUE),
('HOSTEL_MANAGER', 'Hostel Manager', 'Day-to-day hostel operations, room availability, allocations, and student records', TRUE),
('ACCOUNTANT', 'Accountant', 'Fee structures, dues, payments, refunds, and financial reports', TRUE),
('WARDEN', 'Warden', 'Attendance, leave, visitors, notices, and student welfare operations', TRUE),
('STUDENT', 'Student', 'Self-service portal for profile, room details, fees, leave requests, and complaints', TRUE),
('STAFF', 'Staff', 'Perform assigned operational tasks and update permitted records', TRUE);

-- Permissions across modules (VIEW, CREATE, EDIT, DELETE, APPROVE, EXPORT)
INSERT INTO permissions (code, module, action, description) VALUES
('HOSTEL:VIEW', 'HOSTEL', 'VIEW', 'View hostels'),
('HOSTEL:CREATE', 'HOSTEL', 'CREATE', 'Create hostels'),
('HOSTEL:EDIT', 'HOSTEL', 'EDIT', 'Edit hostels'),
('HOSTEL:DELETE', 'HOSTEL', 'DELETE', 'Deactivate/delete hostels'),

('USER:VIEW', 'USER', 'VIEW', 'View users and role assignments'),
('USER:CREATE', 'USER', 'CREATE', 'Create users and assign roles'),
('USER:EDIT', 'USER', 'EDIT', 'Edit users and role assignments'),
('USER:DELETE', 'USER', 'DELETE', 'Deactivate users'),

('BUILDING:VIEW', 'BUILDING', 'VIEW', 'View buildings and floors'),
('BUILDING:CREATE', 'BUILDING', 'CREATE', 'Create buildings and floors'),
('BUILDING:EDIT', 'BUILDING', 'EDIT', 'Edit buildings and floors'),
('BUILDING:DELETE', 'BUILDING', 'DELETE', 'Deactivate buildings and floors'),

('ROOM:VIEW', 'ROOM', 'VIEW', 'View rooms and beds'),
('ROOM:CREATE', 'ROOM', 'CREATE', 'Create rooms and beds'),
('ROOM:EDIT', 'ROOM', 'EDIT', 'Edit rooms and beds'),
('ROOM:DELETE', 'ROOM', 'DELETE', 'Deactivate rooms and beds'),

('STUDENT:VIEW', 'STUDENT', 'VIEW', 'View student profiles'),
('STUDENT:CREATE', 'STUDENT', 'CREATE', 'Register students'),
('STUDENT:EDIT', 'STUDENT', 'EDIT', 'Edit student profiles'),
('STUDENT:DELETE', 'STUDENT', 'DELETE', 'Deactivate students'),
('STUDENT:EXPORT', 'STUDENT', 'EXPORT', 'Export student records'),

('ADMISSION:VIEW', 'ADMISSION', 'VIEW', 'View admissions'),
('ADMISSION:CREATE', 'ADMISSION', 'CREATE', 'Create admissions'),
('ADMISSION:EDIT', 'ADMISSION', 'EDIT', 'Edit admissions'),
('ADMISSION:APPROVE', 'ADMISSION', 'APPROVE', 'Approve or reject admissions'),

('ALLOCATION:VIEW', 'ALLOCATION', 'VIEW', 'View room allocations'),
('ALLOCATION:CREATE', 'ALLOCATION', 'CREATE', 'Allocate beds and check-in'),
('ALLOCATION:EDIT', 'ALLOCATION', 'EDIT', 'Transfer or check-out beds'),

('FEE:VIEW', 'FEE', 'VIEW', 'View fee types, structures, and student dues'),
('FEE:CREATE', 'FEE', 'CREATE', 'Create fee structures and generate dues'),
('FEE:EDIT', 'FEE', 'EDIT', 'Adjust discounts, penalties, or fee structures'),

('PAYMENT:VIEW', 'PAYMENT', 'VIEW', 'View payments and receipts'),
('PAYMENT:CREATE', 'PAYMENT', 'CREATE', 'Record payments'),
('PAYMENT:APPROVE', 'PAYMENT', 'APPROVE', 'Process refunds or reversals'),
('PAYMENT:EXPORT', 'PAYMENT', 'EXPORT', 'Export financial records'),

('ATTENDANCE:VIEW', 'ATTENDANCE', 'VIEW', 'View attendance and leaves'),
('ATTENDANCE:CREATE', 'ATTENDANCE', 'CREATE', 'Mark attendance or submit leave'),
('ATTENDANCE:APPROVE', 'ATTENDANCE', 'APPROVE', 'Approve or reject leaves'),

('VISITOR:VIEW', 'VISITOR', 'VIEW', 'View visitors'),
('VISITOR:CREATE', 'VISITOR', 'CREATE', 'Register visitor entries'),
('VISITOR:EDIT', 'VISITOR', 'EDIT', 'Update visitor exits'),

('COMPLAINT:VIEW', 'COMPLAINT', 'VIEW', 'View complaints'),
('COMPLAINT:CREATE', 'COMPLAINT', 'CREATE', 'Submit complaints'),
('COMPLAINT:EDIT', 'COMPLAINT', 'EDIT', 'Assign and resolve complaints'),

('REPORT:VIEW', 'REPORT', 'VIEW', 'View dashboards and reports'),
('REPORT:EXPORT', 'REPORT', 'EXPORT', 'Export reports'),

('SETTING:VIEW', 'SETTING', 'VIEW', 'View hostel settings'),
('SETTING:EDIT', 'SETTING', 'EDIT', 'Edit hostel settings');

-- SUPER_ADMIN and HOSTEL_ADMIN get all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.code IN ('SUPER_ADMIN', 'HOSTEL_ADMIN');

-- HOSTEL_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'HOSTEL:VIEW', 'BUILDING:VIEW', 'BUILDING:CREATE', 'BUILDING:EDIT',
    'ROOM:VIEW', 'ROOM:CREATE', 'ROOM:EDIT',
    'STUDENT:VIEW', 'STUDENT:CREATE', 'STUDENT:EDIT', 'STUDENT:EXPORT',
    'ADMISSION:VIEW', 'ADMISSION:CREATE', 'ADMISSION:EDIT', 'ADMISSION:APPROVE',
    'ALLOCATION:VIEW', 'ALLOCATION:CREATE', 'ALLOCATION:EDIT',
    'FEE:VIEW', 'PAYMENT:VIEW',
    'ATTENDANCE:VIEW', 'ATTENDANCE:CREATE', 'ATTENDANCE:APPROVE',
    'VISITOR:VIEW', 'VISITOR:CREATE', 'VISITOR:EDIT',
    'COMPLAINT:VIEW', 'COMPLAINT:EDIT', 'REPORT:VIEW', 'REPORT:EXPORT'
) WHERE r.code = 'HOSTEL_MANAGER';

-- ACCOUNTANT
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'HOSTEL:VIEW', 'STUDENT:VIEW', 'ADMISSION:VIEW',
    'FEE:VIEW', 'FEE:CREATE', 'FEE:EDIT',
    'PAYMENT:VIEW', 'PAYMENT:CREATE', 'PAYMENT:APPROVE', 'PAYMENT:EXPORT',
    'REPORT:VIEW', 'REPORT:EXPORT'
) WHERE r.code = 'ACCOUNTANT';

-- WARDEN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'HOSTEL:VIEW', 'BUILDING:VIEW', 'ROOM:VIEW', 'STUDENT:VIEW',
    'ALLOCATION:VIEW',
    'ATTENDANCE:VIEW', 'ATTENDANCE:CREATE', 'ATTENDANCE:APPROVE',
    'VISITOR:VIEW', 'VISITOR:CREATE', 'VISITOR:EDIT',
    'COMPLAINT:VIEW', 'COMPLAINT:EDIT', 'REPORT:VIEW'
) WHERE r.code = 'WARDEN';

-- STUDENT
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'STUDENT:VIEW', 'ALLOCATION:VIEW', 'FEE:VIEW', 'PAYMENT:VIEW',
    'ATTENDANCE:VIEW', 'ATTENDANCE:CREATE', 'COMPLAINT:VIEW', 'COMPLAINT:CREATE'
) WHERE r.code = 'STUDENT';

-- STAFF
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'ROOM:VIEW', 'COMPLAINT:VIEW', 'COMPLAINT:EDIT', 'VISITOR:VIEW', 'VISITOR:CREATE', 'VISITOR:EDIT'
) WHERE r.code = 'STAFF';
