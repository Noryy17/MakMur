CREATE TABLE IF NOT EXISTS place (
  place_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  address VARCHAR(200) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS category (
  category_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  type ENUM('rasa', 'penyajian') NOT NULL,
  UNIQUE KEY uq_category_type_name (type, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS menu (
  menu_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  place_id INT UNSIGNED NOT NULL,
  name VARCHAR(100) NOT NULL,
  price INT UNSIGNED NOT NULL,
  photo_url VARCHAR(500) NULL,
  available BOOLEAN NULL,
  verified_at DATE NOT NULL,
  CONSTRAINT fk_menu_place FOREIGN KEY (place_id) REFERENCES place (place_id)
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS menu_category (
  menu_id INT UNSIGNED NOT NULL,
  category_id INT UNSIGNED NOT NULL,
  PRIMARY KEY (menu_id, category_id),
  CONSTRAINT fk_menu_category_menu FOREIGN KEY (menu_id) REFERENCES menu (menu_id)
    ON DELETE CASCADE,
  CONSTRAINT fk_menu_category_category FOREIGN KEY (category_id) REFERENCES category (category_id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
