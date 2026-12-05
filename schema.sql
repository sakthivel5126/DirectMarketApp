-- Empty schema for local demo use. This file contains no accounts or sample records.
CREATE DATABASE IF NOT EXISTS direct_market_app
  CHARACTER SET utf8mb4;
USE direct_market_app;

CREATE TABLE IF NOT EXISTS farmers (
  phone VARCHAR(20) PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  address VARCHAR(500) NOT NULL,
  aadhaar VARCHAR(12) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
  phone VARCHAR(20) PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  address VARCHAR(500) NOT NULL,
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  aadhaar VARCHAR(12) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
  farmer_phone VARCHAR(20) NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  quantity INT NOT NULL,
  start_date DATE NULL,
  end_date DATE NULL,
  PRIMARY KEY (farmer_phone, product_name),
  CONSTRAINT products_farmer_fk FOREIGN KEY (farmer_phone) REFERENCES farmers(phone)
    ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_phone VARCHAR(20) NOT NULL,
  farmer_phone VARCHAR(20) NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  quantity INT NOT NULL,
  total_price DECIMAL(14,2) NOT NULL,
  order_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT orders_user_fk FOREIGN KEY (user_phone) REFERENCES users(phone)
    ON DELETE CASCADE,
  CONSTRAINT orders_product_fk FOREIGN KEY (farmer_phone, product_name)
    REFERENCES products(farmer_phone, product_name) ON DELETE CASCADE
) ENGINE=InnoDB;
