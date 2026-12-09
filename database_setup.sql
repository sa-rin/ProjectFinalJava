-- ========================================================
-- DATABASE SETUP SCRIPT FOR PHPMYADMIN / MYSQL
-- Project: Shopcart E-Commerce & Finotive Fintech Dashboard
-- Database: spring_auth_db
-- ========================================================

CREATE DATABASE IF NOT EXISTS `spring_auth_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `spring_auth_db`;

-- Drop existing order_items, orders, and products to ensure clean schema update
DROP TABLE IF EXISTS `auction_winners`;
DROP TABLE IF EXISTS `bids`;
DROP TABLE IF EXISTS `auctions`;
DROP TABLE IF EXISTS `cart_items`;
DROP TABLE IF EXISTS `carts`;
DROP TABLE IF EXISTS `payments`;
DROP TABLE IF EXISTS `customers`;
DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `products`;
DROP TABLE IF EXISTS `categories`;
DROP TABLE IF EXISTS `bank_cards`;
DROP TABLE IF EXISTS `transactions`;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(100) NOT NULL UNIQUE,
  `email` VARCHAR(150) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(150) DEFAULT NULL,
  `phone_number` VARCHAR(50) DEFAULT NULL,
  `role` VARCHAR(50) DEFAULT 'ROLE_USER',
  `created_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  `last_login` DATETIME(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Products Table (Matching Image 2 Shopcart)
CREATE TABLE `products` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(150) NOT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `original_price` DECIMAL(10,2) DEFAULT NULL,
  `stock` INT NOT NULL DEFAULT 50,
  `rating` DECIMAL(2,1) DEFAULT 5.0,
  `reviews_count` INT DEFAULT 121,
  `category` VARCHAR(100) DEFAULT 'Headphone',
  `category_id` BIGINT DEFAULT NULL,
  `status` TINYINT(1) NOT NULL DEFAULT 1,
  `image_url` VARCHAR(500) DEFAULT NULL,
  `color` VARCHAR(150) DEFAULT 'Black',
  `badge` VARCHAR(50) DEFAULT NULL,
  `type` VARCHAR(100) DEFAULT 'Wireless',
  `material` VARCHAR(150) DEFAULT NULL,
  `created_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Categories Table
CREATE TABLE `categories` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `item_count` VARCHAR(100) DEFAULT '240 Item Available',
  `icon` VARCHAR(255) DEFAULT 'bi-headphones'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Orders Table
CREATE TABLE `orders` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `order_number` VARCHAR(50) NOT NULL UNIQUE,
  `user_id` BIGINT DEFAULT NULL,
  `customer_name` VARCHAR(150) NOT NULL,
  `email` VARCHAR(150) NOT NULL,
  `phone_number` VARCHAR(50) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `city` VARCHAR(100) DEFAULT NULL,
  `zip_code` VARCHAR(30) DEFAULT NULL,
  `payment_method` VARCHAR(50) DEFAULT 'Credit or Debit card',
  `payment_provider` VARCHAR(30) DEFAULT NULL,
  `payment_reference` VARCHAR(100) DEFAULT NULL,
  `payment_cancel_token` VARCHAR(36) DEFAULT NULL,
  `payment_status` VARCHAR(30) DEFAULT 'PENDING',
  `card_number_masked` VARCHAR(30) DEFAULT NULL,
  `card_holder_name` VARCHAR(100) DEFAULT NULL,
  `subtotal` DECIMAL(10,2) NOT NULL,
  `shipping_fee` DECIMAL(10,2) DEFAULT 0.00,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(50) DEFAULT 'COMPLETED',
  `created_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Order Items Table
CREATE TABLE `order_items` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `order_id` BIGINT NOT NULL,
  `product_id` BIGINT DEFAULT NULL,
  `product_name` VARCHAR(150) NOT NULL,
  `product_image` VARCHAR(500) DEFAULT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `quantity` INT NOT NULL DEFAULT 1,
  `subtotal` DECIMAL(10,2) NOT NULL,
  CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Customer, persistent cart, and recorded payment modules
CREATE TABLE IF NOT EXISTS `customers` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `full_name` VARCHAR(150) NOT NULL,
  `email` VARCHAR(150) NOT NULL UNIQUE,
  `phone_number` VARCHAR(50) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `city` VARCHAR(100) DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `carts` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL UNIQUE,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT `fk_carts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cart_items` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `cart_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  `quantity` INT NOT NULL,
  `auction_id` BIGINT DEFAULT NULL,
  UNIQUE KEY `uk_cart_item_product` (`cart_id`, `product_id`),
  CONSTRAINT `fk_cart_items_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `payments` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `order_id` BIGINT NOT NULL,
  `provider` VARCHAR(30) NOT NULL,
  `reference` VARCHAR(100) DEFAULT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT `fk_payments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Auction, bidding, and winner modules
CREATE TABLE IF NOT EXISTS `auctions` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `product_id` BIGINT NOT NULL,
  `seller_user_id` BIGINT NOT NULL,
  `starting_price` DECIMAL(10,2) NOT NULL,
  `current_price` DECIMAL(10,2) NOT NULL,
  `starts_at` DATETIME(6) NOT NULL,
  `ends_at` DATETIME(6) NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
  CONSTRAINT `fk_auctions_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `fk_auctions_seller` FOREIGN KEY (`seller_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `bids` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `auction_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  KEY `idx_bids_auction_amount` (`auction_id`, `amount`),
  CONSTRAINT `fk_bids_auction` FOREIGN KEY (`auction_id`) REFERENCES `auctions` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bids_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `auction_winners` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `auction_id` BIGINT NOT NULL UNIQUE,
  `bid_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `awarded_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT `fk_winners_auction` FOREIGN KEY (`auction_id`) REFERENCES `auctions` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_winners_bid` FOREIGN KEY (`bid_id`) REFERENCES `bids` (`id`),
  CONSTRAINT `fk_winners_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `product_reviews` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `product_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `reviewer_name` VARCHAR(150) NOT NULL,
  `rating` INT NOT NULL,
  `comment` VARCHAR(1000) NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT `fk_reviews_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reviews_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Bank Cards Table (Matching Image 1 Finotive My Card)
CREATE TABLE `bank_cards` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `card_holder` VARCHAR(100) NOT NULL,
  `card_number` VARCHAR(30) NOT NULL,
  `valid_thru` VARCHAR(10) DEFAULT '18/90',
  `cvv` VARCHAR(10) DEFAULT '235',
  `card_type` VARCHAR(30) DEFAULT 'VISA',
  `theme` VARCHAR(50) DEFAULT 'emerald',
  `balance` DECIMAL(12,2) DEFAULT 48650.00,
  `is_primary` TINYINT(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Transactions Table (Matching Image 1 Finotive Recent Activity)
CREATE TABLE `transactions` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(100) NOT NULL,
  `account_masked` VARCHAR(50) DEFAULT NULL,
  `date_text` VARCHAR(50) DEFAULT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `type` VARCHAR(20) DEFAULT 'INCOME',
  `status` VARCHAR(20) DEFAULT 'COMPLETED',
  `provider` VARCHAR(50) DEFAULT 'paypal',
  `currency` VARCHAR(10) DEFAULT 'USD',
  `created_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========================================================
-- SEED INITIAL DATA (MATCHING SCREENSHOT MOCKUPS)
-- ========================================================

-- Seed Popular Categories from Image 2
INSERT INTO `categories` (`id`, `name`, `item_count`, `icon`) VALUES
(1, 'Furniture', '240 Item Available', 'bi-lamp'),
(2, 'Headphone', '240 Item Available', 'bi-headphones'),
(3, 'Shoe', '240 Item Available', 'bi-bag-dash'),
(4, 'Bag', '240 Item Available', 'bi-handbag'),
(5, 'Laptop', '240 Item Available', 'bi-laptop'),
(6, 'Book', '240 Item Available', 'bi-book');

-- Seed Products from Image 2 (Exact Products and Specs)
INSERT INTO `products` (`id`, `name`, `description`, `price`, `original_price`, `stock`, `rating`, `reviews_count`, `category`, `category_id`, `status`, `image_url`, `color`, `badge`, `type`, `material`) VALUES
(1, 'Wireless Earbuds, IPX8', 'Organic Cotton, fairtrade certified ergonomic earbuds with waterproof nano-coating.', 89.00, 149.00, 45, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600&auto=format&fit=crop&q=80', 'Midnight Black', 'Popular', 'In-Ear', 'Organic Cotton, fairtrade certified'),
(2, 'AirPods Max', 'A perfect balance of high-fidelity audio and the effortless magic of AirPods with active noise cancellation.', 559.00, 699.00, 30, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=600&auto=format&fit=crop&q=80', 'Pink', 'Best Seller', 'Over-Ear', 'Anodized Aluminum'),
(3, 'Bose BT Earphones', 'Table with air purifier, stained venner/black acoustics with signature deep bass.', 289.00, 349.00, 25, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&auto=format&fit=crop&q=80', 'Matte Black', 'Hot Deal', 'Wireless', 'Table with air purifier, stained venner/black'),
(4, 'VIVEFOX Headphones', 'Wired Stereo Headsets With Mic for high-clarity voice calls and gaming.', 39.00, 79.00, 70, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1583394838336-acd977736f90?w=600&auto=format&fit=crop&q=80', 'Fire Red', '50% Off', 'Wired', 'Wired Stereo Headsets With Mic'),
(5, 'JBL TUNE 600BTNC', 'Premium Bone Conduction Open Ear Bluetooth with lightweight comfortable fit.', 59.00, 119.00, 50, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1484704849700-f032a568e944?w=600&auto=format&fit=crop&q=80', 'Graphite', 'Sale', 'Noise Canceling', 'Premium Bone Conduction Open Ear Bluetooth'),
(6, 'TAGRY Bluetooth', '256, 8 core GPU, 8 GB digital power display with dual LED charging case.', 109.00, 199.00, 60, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=600&auto=format&fit=crop&q=80', 'Cyberpunk Black', 'Trending', 'In-Ear', '256, 8 core GPU, 8 GB'),
(7, 'Monster MNFLEX', 'Flex Active Noise Canceling Bluetooth with flexible neckband and magnetic earbuds.', 89.75, 159.00, 40, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1577174881658-0f30ed549adc?w=600&auto=format&fit=crop&q=80', 'Obsidian', 'Featured', 'Neckband', 'Flex Active Noise Canceling Bluetooth'),
(8, 'Mpow CH6', 'Kids Headphones with safe 85dB volume limiter and durable tangle-free wire.', 569.00, 699.00, 15, 5.0, 121, 'Headphone', 2, 1, 'https://images.unsplash.com/photo-1545127398-14699f92334b?w=600&auto=format&fit=crop&q=80', 'Sky Blue', 'Premium', 'Kids', 'Kids Headphones');

-- Seed Finotive Card (Lucia Esperanza, VISA, 3892 7835)
INSERT INTO `bank_cards` (`id`, `card_holder`, `card_number`, `valid_thru`, `cvv`, `card_type`, `theme`, `balance`, `is_primary`) VALUES
(1, 'Lucia Esperanza', '3892 7835', '18/90', '235', 'VISA', 'emerald', 48650.00, 1);

-- Seed Finotive Recent Transactions from Image 1
INSERT INTO `transactions` (`id`, `title`, `account_masked`, `date_text`, `amount`, `type`, `status`, `provider`, `currency`) VALUES
(1, 'Paypal', '******870932', '18 September, 2025', 89.00, 'INCOME', 'COMPLETED', 'paypal', 'USD'),
(2, 'Paypal', '******870932', '18 September, 2025', 89.00, 'INCOME', 'COMPLETED', 'paypal', 'USD'),
(3, 'Wise', '******870932', '17 September, 2025', 30.00, 'INCOME', 'COMPLETED', 'wise', 'USD'),
(4, 'Dropbox', '******870932', '12 September, 2025', 75.00, 'EXPENSE', 'COMPLETED', 'dropbox', 'USD');
