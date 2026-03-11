-- Audit log table untuk mencatat semua operasi CRUD
CREATE TABLE IF NOT EXISTS audit_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    action      VARCHAR(10)  NOT NULL,   -- CREATE, UPDATE, DELETE, READ
    note_id     VARCHAR(36)  NOT NULL,
    note_title  VARCHAR(255),
    performed_at TIMESTAMP   NOT NULL,
    description  VARCHAR(500)
);
