-- Fragmented "government" tables (simulated). Same MySQL DB, separate tables.
-- In production these could be separate databases or schemas.

-- Fragment 1: e.g. State pension register
CREATE TABLE IF NOT EXISTS pension_register_fragment_1 (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aadhaar VARCHAR(12) NOT NULL,
    beneficiary_name VARCHAR(150) NOT NULL,
    date_of_birth DATE NULL,
    scheme_id BIGINT NULL,
    scheme_name VARCHAR(200) NULL,
    enrolled_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_aadhaar (aadhaar),
    INDEX idx_scheme (scheme_id),
    INDEX idx_name_dob (beneficiary_name(50), date_of_birth)
);

-- Fragment 2: e.g. Central pension register
CREATE TABLE IF NOT EXISTS pension_register_fragment_2 (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aadhaar VARCHAR(12) NOT NULL,
    beneficiary_name VARCHAR(150) NOT NULL,
    date_of_birth DATE NULL,
    scheme_id BIGINT NULL,
    scheme_name VARCHAR(200) NULL,
    enrolled_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_aadhaar (aadhaar),
    INDEX idx_scheme (scheme_id),
    INDEX idx_name_dob (beneficiary_name(50), date_of_birth)
);

-- Optional: employment fragment for eligibility checks
CREATE TABLE IF NOT EXISTS employment_fragment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aadhaar VARCHAR(12) NOT NULL,
    employer VARCHAR(200) NULL,
    status VARCHAR(50) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_aadhaar (aadhaar)
);
