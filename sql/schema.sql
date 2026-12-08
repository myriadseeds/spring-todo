CREATE DATABASE IF NOT EXISTS todo_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'todo_user'@'localhost' IDENTIFIED BY 'todo_pass';
GRANT ALL PRIVILEGES ON todo_db.* TO 'todo_user'@'localhost';
FLUSH PRIVILEGES;

USE todo_db;

CREATE TABLE IF NOT EXISTS todo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    status TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL,
    priority TINYINT NOT NULL DEFAULT 1,
    due_date DATE NULL,
    parent_id BIGINT NULL,
    recurrence TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_todo_parent FOREIGN KEY (parent_id) REFERENCES todo (id)
);

-- 태그 기능 (2026-12-07 추가)
CREATE TABLE IF NOT EXISTS tag (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (name)
);

CREATE TABLE IF NOT EXISTS todo_tag (
    todo_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (todo_id, tag_id),
    CONSTRAINT fk_todo_tag_todo FOREIGN KEY (todo_id) REFERENCES todo (id),
    CONSTRAINT fk_todo_tag_tag FOREIGN KEY (tag_id) REFERENCES tag (id)
);