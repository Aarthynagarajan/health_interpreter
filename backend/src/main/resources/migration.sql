-- Migration Script: Add source and confidence metadata to tables

-- Update reference_ranges table
ALTER TABLE reference_ranges ADD COLUMN IF NOT EXISTS source VARCHAR(20) DEFAULT 'DATABASE';
ALTER TABLE reference_ranges ADD COLUMN IF NOT EXISTS confidence DOUBLE DEFAULT 100.0;

-- Update test_results table
ALTER TABLE test_results ADD COLUMN IF NOT EXISTS source VARCHAR(20) DEFAULT 'DATABASE';
ALTER TABLE test_results ADD COLUMN IF NOT EXISTS explanation TEXT NULL;
ALTER TABLE test_results ADD COLUMN IF NOT EXISTS reference_range_str VARCHAR(100) NULL;

-- Update reports table
ALTER TABLE reports ADD COLUMN IF NOT EXISTS document_type VARCHAR(50) DEFAULT 'Lab Report';
ALTER TABLE reports ADD COLUMN IF NOT EXISTS quality_score INT DEFAULT 100;
ALTER TABLE reports ADD COLUMN IF NOT EXISTS classification_confidence DOUBLE DEFAULT 100.0;

-- Create ai_reference_cache table
CREATE TABLE IF NOT EXISTS ai_reference_cache (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_name VARCHAR(100) NOT NULL UNIQUE,
    reference_range VARCHAR(100) NOT NULL,
    explanation TEXT NULL,
    confidence DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create chat_sessions table
CREATE TABLE IF NOT EXISTS chat_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    report_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_sessions_report FOREIGN KEY (report_id) REFERENCES reports(id) ON DELETE CASCADE,
    INDEX idx_chat_sessions_user (user_id),
    INDEX idx_chat_sessions_report (report_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create chat_messages table
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL, -- USER, ASSISTANT
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_messages_session FOREIGN KEY (session_id) REFERENCES chat_sessions(id) ON DELETE CASCADE,
    INDEX idx_chat_messages_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

