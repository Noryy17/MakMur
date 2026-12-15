CREATE TABLE IF NOT EXISTS `user` (
  user_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  password_hash VARCHAR(60) NOT NULL,
  role ENUM('user', 'admin') NOT NULL DEFAULT 'user',
  refresh_token_hash CHAR(64) NULL,
  refresh_expires_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
