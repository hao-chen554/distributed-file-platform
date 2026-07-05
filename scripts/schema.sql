CREATE DATABASE IF NOT EXISTS file_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE file_platform;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(128) NOT NULL,
  role VARCHAR(32) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS file_metadata (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  original_name VARCHAR(255) NOT NULL,
  md5 CHAR(32) NOT NULL,
  size BIGINT NOT NULL,
  chunk_size INT NOT NULL,
  total_chunks INT NOT NULL,
  status VARCHAR(32) NOT NULL,
  bucket VARCHAR(128) NOT NULL,
  object_name VARCHAR(512) NOT NULL,
  content_type VARCHAR(128),
  fail_reason VARCHAR(1024),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_file_user_status (user_id, status),
  KEY idx_file_md5 (md5),
  UNIQUE KEY uk_file_user_md5 (user_id, md5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS upload_chunk (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  file_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  file_md5 CHAR(32) NOT NULL,
  chunk_index INT NOT NULL,
  chunk_size BIGINT NOT NULL,
  chunk_path VARCHAR(512) NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_chunk_file_index (file_id, chunk_index),
  KEY idx_chunk_md5 (file_md5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS process_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  file_id BIGINT NOT NULL,
  task_name VARCHAR(128) NOT NULL,
  task_type VARCHAR(32) NOT NULL,
  task_param VARCHAR(512),
  status VARCHAR(32) NOT NULL,
  priority INT NOT NULL DEFAULT 0,
  routing_strategy VARCHAR(32) NOT NULL,
  total_shards INT NOT NULL DEFAULT 0,
  success_shards INT NOT NULL DEFAULT 0,
  failed_shards INT NOT NULL DEFAULT 0,
  processed_count BIGINT NOT NULL DEFAULT 0,
  result_bucket VARCHAR(128),
  result_object VARCHAR(512),
  fail_reason VARCHAR(1024),
  start_time DATETIME,
  end_time DATETIME,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_task_user_status (user_id, status),
  KEY idx_task_schedule (status, priority, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sub_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id BIGINT NOT NULL,
  file_id BIGINT NOT NULL,
  shard_index INT NOT NULL,
  start_line BIGINT NOT NULL,
  end_line BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  retry_count INT NOT NULL DEFAULT 0,
  processed_count BIGINT NOT NULL DEFAULT 0,
  result_object VARCHAR(512),
  executor_id VARCHAR(128),
  fail_reason VARCHAR(1024),
  start_time DATETIME,
  end_time DATETIME,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_subtask_task_shard (task_id, shard_index),
  KEY idx_subtask_status (task_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS task_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id BIGINT NOT NULL,
  sub_task_id BIGINT,
  level VARCHAR(16) NOT NULL,
  message VARCHAR(1024) NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_log_task_time (task_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS executor_node (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  executor_id VARCHAR(128) NOT NULL,
  host VARCHAR(64) NOT NULL,
  port INT NOT NULL,
  status VARCHAR(32) NOT NULL,
  current_load INT NOT NULL DEFAULT 0,
  last_heartbeat_time DATETIME NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_executor_id (executor_id),
  KEY idx_executor_status_load (status, current_load)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sys_user (username, password, role, enabled)
VALUES
('admin', '$2b$12$.cZTP6tdfv4pv5U63MU6neZbwas6TqGe9KJjzvTCG32aVqyxzUCHG', 'ADMIN', 1),
('demo', '$2b$12$n3Cn1VzOD0yEF9Q4rRhAD.BN06Qmxb2f2dXAKwWK1GoXjDz48gxYS', 'USER', 1)
ON DUPLICATE KEY UPDATE username = VALUES(username);
