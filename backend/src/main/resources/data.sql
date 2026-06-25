-- Reference Ranges Seed Data

INSERT INTO reference_ranges (test_name, min_value, max_value, unit, gender, min_age, max_age) VALUES
-- Hemoglobin
('Hemoglobin', 13.8, 17.2, 'g/dL', 'MALE', 0, 150),
('Hemoglobin', 12.1, 15.1, 'g/dL', 'FEMALE', 0, 150),
('Hemoglobin', 12.0, 16.0, 'g/dL', 'ALL', 0, 150),

-- Ferritin
('Ferritin', 20.0, 300.0, 'ng/mL', 'MALE', 0, 150),
('Ferritin', 15.0, 150.0, 'ng/mL', 'FEMALE', 0, 150),
('Ferritin', 15.0, 200.0, 'ng/mL', 'ALL', 0, 150),

-- TSH
('TSH', 0.4, 4.0, 'uIU/mL', 'ALL', 0, 150),
('TSH', 0.4, 4.0, 'mIU/L', 'ALL', 0, 150),

-- Vitamin D
('Vitamin D', 30.0, 100.0, 'ng/mL', 'ALL', 0, 150),

-- Vitamin B12
('Vitamin B12', 200.0, 900.0, 'pg/mL', 'ALL', 0, 150),

-- Glucose
('Glucose', 70.0, 100.0, 'mg/dL', 'ALL', 0, 150),

-- HbA1c
('HbA1c', 4.0, 5.6, '%', 'ALL', 0, 150),

-- Creatinine
('Creatinine', 0.7, 1.3, 'mg/dL', 'MALE', 0, 150),
('Creatinine', 0.6, 1.1, 'mg/dL', 'FEMALE', 0, 150),
('Creatinine', 0.6, 1.2, 'mg/dL', 'ALL', 0, 150),

-- eGFR
('eGFR', 90.0, 150.0, 'mL/min/1.73m2', 'ALL', 0, 150),

-- Cholesterol
('Cholesterol', 120.0, 200.0, 'mg/dL', 'ALL', 0, 150),

-- HDL
('HDL', 40.0, 60.0, 'mg/dL', 'MALE', 0, 150),
('HDL', 50.0, 60.0, 'mg/dL', 'FEMALE', 0, 150),
('HDL', 40.0, 60.0, 'mg/dL', 'ALL', 0, 150),

-- LDL
('LDL', 50.0, 100.0, 'mg/dL', 'ALL', 0, 150),

-- Triglycerides
('Triglycerides', 30.0, 150.0, 'mg/dL', 'ALL', 0, 150),

-- WBC
('WBC', 4.5, 11.0, 'k/uL', 'ALL', 0, 150),
('WBC', 4.5, 11.0, 'x10^3/uL', 'ALL', 0, 150),

-- RBC
('RBC', 4.5, 5.9, 'M/uL', 'MALE', 0, 150),
('RBC', 4.1, 5.1, 'M/uL', 'FEMALE', 0, 150),
('RBC', 4.0, 5.5, 'x10^6/uL', 'ALL', 0, 150),

-- Platelets
('Platelets', 150.0, 450.0, 'k/uL', 'ALL', 0, 150),
('Platelets', 150.0, 450.0, 'x10^3/uL', 'ALL', 0, 150);

-- Initial Users
-- admin / admin123 -> $2a$10$rN2Zz.oB241lA19fX8/sQusVq2wYq/t1dGqM6VmWdly0jYv5vXb5q
-- user / user123   -> $2a$10$wK1m.z8Gg827sKjXoY1t9uQWlhMle.7t9w1aE/h7QcI2r/uVpQ11.
INSERT INTO users (username, email, password_hash, role) VALUES
('admin', 'admin@healthreport.com', '$2a$10$rN2Zz.oB241lA19fX8/sQusVq2wYq/t1dGqM6VmWdly0jYv5vXb5q', 'ROLE_ADMIN'),
('user', 'user@healthreport.com', '$2a$10$wK1m.z8Gg827sKjXoY1t9uQWlhMle.7t9w1aE/h7QcI2r/uVpQ11.', 'ROLE_USER');
