-- Reference MySQL 8 schema. Mounted into the MySQL container by docker-compose.
-- Hibernate (DDL_AUTO=update) will also reconcile any differences; set DDL_AUTO=none to rely on this file only.
CREATE DATABASE IF NOT EXISTS ems CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ems;

CREATE TABLE IF NOT EXISTS users (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name   VARCHAR(120) NOT NULL,
  email       VARCHAR(160) NOT NULL,
  password    VARCHAR(255) NOT NULL,
  role        VARCHAR(20)  NOT NULL,
  department  VARCHAR(255),
  designation VARCHAR(255),
  phone       VARCHAR(255),
  salary      DECIMAL(12,2),
  active      BIT(1) NOT NULL DEFAULT 1,
  joined_on   DATE,
  manager_id  BIGINT,
  created_at  DATETIME(6) NOT NULL,
  CONSTRAINT uk_users_email UNIQUE (email),
  CONSTRAINT fk_users_manager FOREIGN KEY (manager_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  work_date  DATE NOT NULL,
  clock_in   DATETIME(6) NOT NULL,
  clock_out  DATETIME(6),
  CONSTRAINT uk_attendance_user_date UNIQUE (user_id, work_date),
  CONSTRAINT fk_attendance_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS leave_requests (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_id    BIGINT NOT NULL,
  type           VARCHAR(20) NOT NULL,
  start_date     DATE NOT NULL,
  end_date       DATE NOT NULL,
  reason         VARCHAR(500) NOT NULL,
  status         VARCHAR(20) NOT NULL,
  reviewed_by    BIGINT,
  review_comment VARCHAR(500),
  created_at     DATETIME(6) NOT NULL,
  CONSTRAINT fk_leave_employee FOREIGN KEY (employee_id) REFERENCES users(id),
  CONSTRAINT fk_leave_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tasks (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(200) NOT NULL,
  description TEXT,
  status      VARCHAR(20) NOT NULL,
  priority    VARCHAR(10) NOT NULL,
  due_date    DATE NOT NULL,
  created_by  BIGINT NOT NULL,
  assigned_to BIGINT NOT NULL,
  created_at  DATETIME(6) NOT NULL,
  updated_at  DATETIME(6) NOT NULL,
  INDEX idx_tasks_assignee (assigned_to),
  INDEX idx_tasks_creator (created_by),
  CONSTRAINT fk_tasks_creator  FOREIGN KEY (created_by)  REFERENCES users(id),
  CONSTRAINT fk_tasks_assignee FOREIGN KEY (assigned_to) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS task_comments (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  task_id    BIGINT NOT NULL,
  author_id  BIGINT NOT NULL,
  parent_id  BIGINT,
  message    TEXT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  INDEX idx_comments_task (task_id),
  CONSTRAINT fk_comments_task   FOREIGN KEY (task_id)   REFERENCES tasks(id),
  CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES users(id),
  CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES task_comments(id)
) ENGINE=InnoDB;
