-- Taslak (tasarım dokümanı §6). Kişi 1 tamamlar: seed verisi ve şifre hash'leri.
CREATE DATABASE IF NOT EXISTS group13_ecommerce CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE group13_ecommerce;

CREATE TABLE users (
  user_id       INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  name          VARCHAR(60)  NOT NULL,
  surname       VARCHAR(60)  NOT NULL,
  role          ENUM('CUSTOMER','SELLER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  seller_status ENUM('NONE','PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'NONE',
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
  product_id        INT AUTO_INCREMENT PRIMARY KEY,
  seller_id         INT NOT NULL,
  name              VARCHAR(120) NOT NULL,
  category          ENUM('HOME_FURNITURE','STATIONERY_OFFICE','ELECTRONICS') NOT NULL,
  price             DECIMAL(10,2) NOT NULL CHECK (price >= 0), -- KDV hariç
  product_condition ENUM('NEW','SECOND_HAND') NOT NULL,
  vat_rate          DECIMAL(4,2) NOT NULL,
  stock             INT NOT NULL CHECK (stock >= 0),
  avg_rating        DECIMAL(3,2) NOT NULL DEFAULT 0,
  rating_count      INT NOT NULL DEFAULT 0,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (seller_id) REFERENCES users(user_id)
);

CREATE TABLE cart_items (
  cart_item_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id      INT NOT NULL,
  product_id   INT NOT NULL,
  quantity     INT NOT NULL CHECK (quantity > 0),
  UNIQUE (user_id, product_id),
  FOREIGN KEY (user_id)    REFERENCES users(user_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE orders (
  order_id       INT AUTO_INCREMENT PRIMARY KEY,
  user_id        INT NOT NULL,
  items_total    DECIMAL(10,2) NOT NULL,
  shipping_fee   DECIMAL(10,2) NOT NULL,
  discount       DECIMAL(10,2) NOT NULL DEFAULT 0,
  total          DECIMAL(10,2) NOT NULL,
  coupon_id      INT NULL,
  payment_method VARCHAR(10) NOT NULL DEFAULT 'COD',
  status         VARCHAR(15) NOT NULL DEFAULT 'DELIVERED',
  spin_available BOOLEAN NOT NULL DEFAULT 1,
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE coupons (
  coupon_id       INT AUTO_INCREMENT PRIMARY KEY,
  user_id         INT NOT NULL,
  code            VARCHAR(20) NOT NULL UNIQUE,
  type            ENUM('PERCENT','FIXED') NOT NULL,
  value           DECIMAL(10,2) NOT NULL,
  is_used         BOOLEAN NOT NULL DEFAULT 0,
  earned_order_id INT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id)         REFERENCES users(user_id),
  FOREIGN KEY (earned_order_id) REFERENCES orders(order_id)
);

ALTER TABLE orders ADD FOREIGN KEY (coupon_id) REFERENCES coupons(coupon_id);

CREATE TABLE order_items (
  order_item_id INT AUTO_INCREMENT PRIMARY KEY,
  order_id      INT NOT NULL,
  product_id    INT NOT NULL,
  seller_id     INT NOT NULL,
  quantity      INT NOT NULL,
  unit_price    DECIMAL(10,2) NOT NULL, -- satın alma anının fiyatı
  vat_rate      DECIMAL(4,2) NOT NULL,
  FOREIGN KEY (order_id)   REFERENCES orders(order_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id),
  FOREIGN KEY (seller_id)  REFERENCES users(user_id)
);

CREATE TABLE ratings (
  rating_id  INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL,
  product_id INT NOT NULL,
  score      TINYINT NOT NULL CHECK (score BETWEEN 1 AND 5),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (user_id, product_id),
  FOREIGN KEY (user_id)    REFERENCES users(user_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE action_log (
  log_id       INT AUTO_INCREMENT PRIMARY KEY,
  actor_id     INT NOT NULL,
  action_type  VARCHAR(40) NOT NULL,
  target_type  VARCHAR(40) NOT NULL,
  target_id    INT NOT NULL,
  old_value    TEXT,
  new_value    TEXT,
  performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  undone       BOOLEAN NOT NULL DEFAULT 0,
  FOREIGN KEY (actor_id) REFERENCES users(user_id)
);
