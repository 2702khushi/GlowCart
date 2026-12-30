-- =====================================================================
-- GlowCart - Online Cosmetics Store
-- Complete database script (MySQL 8.0.16 or newer)
--
-- WARNING: this script deletes and re-creates the glowcart database.
-- Run it again whenever you want to go back to the original sample data.
-- =====================================================================

DROP DATABASE IF EXISTS glowcart;
CREATE DATABASE glowcart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE glowcart;

-- ---------------------------------------------------------------------
-- PART 1: TABLES (a parent table is always created before its children)
-- ---------------------------------------------------------------------

-- 1. Customers
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(10)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,          -- salt:hash, never the real password
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Administrators (kept apart from customers)
CREATE TABLE admin (
    admin_id      INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL
);

-- 3. Product categories
CREATE TABLE categories (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50)  NOT NULL UNIQUE,
    description   VARCHAR(255) NOT NULL,
    image         VARCHAR(100) NOT NULL           -- file name only, not the full path
);

-- 4. Products
CREATE TABLE products (
    product_id      INT AUTO_INCREMENT PRIMARY KEY,
    category_id     INT           NOT NULL,
    product_name    VARCHAR(100)  NOT NULL,
    description     TEXT          NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    stock           INT           NOT NULL DEFAULT 0,
    low_stock_limit INT           NOT NULL DEFAULT 10,  -- alert when stock <= this number
    image           VARCHAR(100)  NOT NULL,
    ingredients     TEXT          NOT NULL,             -- full ingredient list
    key_ingredients TEXT          NOT NULL,             -- one "Name: purpose" per line
    rating          DECIMAL(2,1)  NOT NULL DEFAULT 0.0, -- demo rating, 0.0 to 5.0
    rating_count    INT           NOT NULL DEFAULT 0,   -- demo number of ratings
    is_featured     BOOLEAN       NOT NULL DEFAULT FALSE,
    is_active       BOOLEAN       NOT NULL DEFAULT TRUE, -- FALSE = deleted by the admin
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP, -- used for New Arrivals
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (category_id),
    CONSTRAINT chk_products_price   CHECK (price > 0),
    CONSTRAINT chk_products_stock   CHECK (stock >= 0),
    CONSTRAINT chk_products_limit   CHECK (low_stock_limit >= 0),
    CONSTRAINT chk_products_rating  CHECK (rating BETWEEN 0 AND 5 AND rating_count >= 0)
);

-- 5. Suitable skin types: one row for each product + skin type pair
CREATE TABLE product_skin_types (
    product_id INT NOT NULL,
    skin_type  ENUM('Normal', 'Oily', 'Dry', 'Combination') NOT NULL,
    PRIMARY KEY (product_id, skin_type),          -- composite key stops duplicates
    CONSTRAINT fk_skin_product FOREIGN KEY (product_id)
        REFERENCES products (product_id) ON DELETE CASCADE
);

-- 6. Shopping cart
CREATE TABLE cart (
    cart_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL DEFAULT 1,
    CONSTRAINT uq_cart UNIQUE (user_id, product_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id)
        REFERENCES products (product_id) ON DELETE CASCADE,
    CONSTRAINT chk_cart_quantity CHECK (quantity > 0)
);

-- 7. Wishlist
CREATE TABLE wishlist (
    wishlist_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT      NOT NULL,
    product_id  INT      NOT NULL,
    added_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_wishlist UNIQUE (user_id, product_id),
    CONSTRAINT fk_wishlist_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_wishlist_product FOREIGN KEY (product_id)
        REFERENCES products (product_id) ON DELETE CASCADE
);

-- 8. Orders (one row per order)
CREATE TABLE orders (
    order_id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT           NOT NULL,
    customer_name    VARCHAR(100)  NOT NULL,
    phone            VARCHAR(10)   NOT NULL,
    delivery_address VARCHAR(500)  NOT NULL,
    total_amount     DECIMAL(10,2) NOT NULL,
    payment_method   VARCHAR(30)   NOT NULL DEFAULT 'Cash on Delivery',
    status           ENUM('Pending', 'Confirmed', 'Shipped', 'Delivered', 'Cancelled')
                                   NOT NULL DEFAULT 'Pending',
    order_date       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT chk_orders_total CHECK (total_amount >= 0)
);

-- 9. Order items (one row per product inside an order)
--    The name and price are copied here so that old orders stay correct
--    even if the admin changes the product later.
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id      INT           NOT NULL,
    product_id    INT           NOT NULL,
    product_name  VARCHAR(100)  NOT NULL,
    price         DECIMAL(10,2) NOT NULL,
    quantity      INT           NOT NULL,
    CONSTRAINT uq_order_items UNIQUE (order_id, product_id),
    CONSTRAINT fk_items_order FOREIGN KEY (order_id)
        REFERENCES orders (order_id) ON DELETE CASCADE,
    CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products (product_id),
    CONSTRAINT chk_items_quantity CHECK (quantity > 0)
);

-- ---------------------------------------------------------------------
-- PART 2: SAMPLE DATA
-- ---------------------------------------------------------------------

-- Demo admin login: admin / Admin@123
INSERT INTO admin (username, password_hash, full_name) VALUES
('admin', 'M7+Md3zGjq1ZgaG5IEiPcg==:ETFRJyrWTFVHBrR59PZUV/PEaOrF/Ij9a6eVFdKT9lw=', 'GlowCart Admin');

-- Demo customers. All three use the password Customer@123.
-- The hashes differ because every password gets its own random salt.
INSERT INTO users (user_id, full_name, email, phone, password_hash, created_at) VALUES
(1, 'Ananya Sharma', 'ananya@example.com', '9000000001', 'DH49M1J9XuaZtTKc4w5wOw==:w4Ye/X6faatqlQKFtkqFH/pNMw6AgqdOEqeqhKupXCU=', NOW() - INTERVAL 30 DAY),
(2, 'Rahul Verma',   'rahul@example.com',  '9000000002', 'yN32oPwQ4gVeb+Pv19RhWA==:1bI8uuY/NLsFyPuRdtLI4OcNNCsSNtNZ9q/S4SCPe/o=', NOW() - INTERVAL 25 DAY),
(3, 'Meera Nair',    'meera@example.com',  '9000000003', 'eMces0i5/ku4L09mnDkQVA==:MwzSz0Squgtx4Mv8PBSz7yj4JC+x/tbeI+ash1Nk8O0=', NOW() - INTERVAL 12 DAY);

INSERT INTO categories (category_id, category_name, description, image) VALUES
(1, 'Skincare',      'Serums, cleansers, creams and sun care for a daily routine.', 'skincare.svg'),
(2, 'Makeup',        'Everyday colour for lips, eyes and face.',                    'makeup.svg'),
(3, 'Haircare',      'Shampoos, oils and masks for soft, healthy-looking hair.',    'haircare.svg'),
(4, 'Personal Care', 'Body, hand and lip care essentials.',                         'personal-care.svg');

INSERT INTO products
(product_id, category_id, product_name, description, price, stock, image,
 ingredients, key_ingredients, rating, rating_count, is_featured, created_at) VALUES

-- Skincare
(1, 1, 'Vitamin C Radiance Serum',
 'A lightweight daily serum that leaves skin looking fresh and bright.',
 599.00, 40, 'vitamin-c-serum.svg',
 'Aqua, Ascorbyl Glucoside, Glycerin, Sodium Hyaluronate, Tocopherol, Phenoxyethanol',
 'Ascorbyl Glucoside: a form of vitamin C commonly used for a brighter look\nTocopherol: vitamin E, commonly used as an antioxidant',
 4.6, 128, TRUE, NOW() - INTERVAL 60 DAY),

(2, 1, 'Hyaluronic Hydra Gel',
 'A cooling water gel that absorbs quickly and does not feel sticky.',
 449.00, 55, 'hyaluronic-gel.svg',
 'Aqua, Glycerin, Sodium Hyaluronate, Aloe Barbadensis Leaf Juice, Carbomer, Phenoxyethanol',
 'Sodium Hyaluronate: commonly used to hold moisture on the skin surface\nGlycerin: commonly used as a humectant to attract water',
 4.4, 96, FALSE, NOW() - INTERVAL 50 DAY),

(3, 1, 'Niacinamide Balance Serum',
 'A simple water-based serum for a smooth, balanced look.',
 499.00, 6, 'niacinamide-serum.svg',
 'Aqua, Niacinamide, Zinc PCA, Glycerin, Xanthan Gum, Phenoxyethanol',
 'Niacinamide: vitamin B3, commonly used to improve the look of uneven tone\nZinc PCA: commonly used in products made for oily skin',
 4.5, 110, TRUE, NOW() - INTERVAL 45 DAY),

(4, 1, 'Ceramide Rich Night Cream',
 'A rich night cream that keeps skin feeling soft until morning.',
 699.00, 30, 'ceramide-cream.svg',
 'Aqua, Glycerin, Butyrospermum Parkii Butter, Ceramide NP, Squalane, Cetearyl Alcohol, Phenoxyethanol',
 'Ceramide NP: commonly used to support the skin moisture barrier\nSqualane: commonly used to soften skin',
 4.7, 74, TRUE, NOW() - INTERVAL 5 DAY),

(5, 1, 'Daily Sunscreen SPF 50',
 'A light daily sunscreen lotion with a comfortable finish.',
 549.00, 60, 'sunscreen.svg',
 'Aqua, Zinc Oxide, Titanium Dioxide, Glycerin, Dimethicone, Tocopherol, Phenoxyethanol',
 'Zinc Oxide: a mineral UV filter\nTitanium Dioxide: a mineral UV filter',
 4.5, 150, TRUE, NOW() - INTERVAL 40 DAY),

(6, 1, 'Green Tea Foaming Cleanser',
 'A gentle foaming face wash for morning and evening use.',
 299.00, 45, 'green-tea-cleanser.svg',
 'Aqua, Cocamidopropyl Betaine, Glycerin, Camellia Sinensis Leaf Extract, Citric Acid, Sodium Benzoate',
 'Camellia Sinensis Leaf Extract: green tea, commonly used as an antioxidant\nCocamidopropyl Betaine: a mild cleansing agent',
 4.2, 63, FALSE, NOW() - INTERVAL 35 DAY),

-- Makeup
(7, 2, 'Velvet Matte Lipstick',
 'A smooth matte lipstick in a wearable rose shade.',
 399.00, 70, 'matte-lipstick.svg',
 'Ricinus Communis Seed Oil, Candelilla Cera, Cera Alba, Tocopherol, Iron Oxides, Mica',
 'Ricinus Communis Seed Oil: castor oil, commonly used for smooth glide\nIron Oxides: pigments that give colour',
 4.6, 182, TRUE, NOW() - INTERVAL 55 DAY),

(8, 2, 'Silk Finish Foundation',
 'Medium-coverage liquid foundation with a natural satin finish.',
 799.00, 25, 'foundation.svg',
 'Aqua, Dimethicone, Titanium Dioxide, Glycerin, Iron Oxides, Mica, Phenoxyethanol',
 'Dimethicone: commonly used to give a smooth feel\nMica: a mineral commonly used for a soft glow',
 4.1, 58, FALSE, NOW() - INTERVAL 30 DAY),

(9, 2, 'Volume Lift Mascara',
 'A buildable black mascara for fuller-looking lashes.',
 449.00, 4, 'mascara.svg',
 'Aqua, Cera Alba, Copernicia Cerifera Cera, Iron Oxides, Panthenol, Phenoxyethanol',
 'Cera Alba: beeswax, commonly used to add body\nPanthenol: provitamin B5, commonly used for conditioning',
 4.3, 87, FALSE, NOW() - INTERVAL 28 DAY),

(10, 2, 'Soft Blush Compact',
 'A finely milled powder blush in a soft peach-pink shade.',
 379.00, 35, 'blush-compact.svg',
 'Talc, Mica, Zinc Stearate, Dimethicone, Iron Oxides, Tocopheryl Acetate',
 'Mica: a mineral commonly used for a soft glow\nZinc Stearate: commonly used to help powder stick evenly',
 4.4, 49, TRUE, NOW() - INTERVAL 3 DAY),

(11, 2, 'Smooth Kajal Pencil',
 'A creamy deep-black kajal that glides on easily.',
 199.00, 90, 'kajal-pencil.svg',
 'Ricinus Communis Seed Oil, Cera Alba, Iron Oxides, Prunus Amygdalus Dulcis Oil, Tocopherol',
 'Iron Oxides: pigments that give colour\nPrunus Amygdalus Dulcis Oil: sweet almond oil, commonly used for softness',
 4.2, 134, FALSE, NOW() - INTERVAL 26 DAY),

-- Haircare
(12, 3, 'Argan Smooth Hair Oil',
 'A light finishing oil that adds shine and tames dry ends.',
 349.00, 50, 'argan-hair-oil.svg',
 'Cyclopentasiloxane, Dimethiconol, Argania Spinosa Kernel Oil, Tocopherol, Parfum',
 'Argania Spinosa Kernel Oil: argan oil, commonly used to soften hair\nDimethiconol: commonly used to add shine',
 4.5, 92, TRUE, NOW() - INTERVAL 38 DAY),

(13, 3, 'Gentle Daily Shampoo',
 'A mild shampoo for regular washing and clean, fresh hair.',
 329.00, 48, 'daily-shampoo.svg',
 'Aqua, Cocamidopropyl Betaine, Decyl Glucoside, Glycerin, Panthenol, Sodium Benzoate, Parfum',
 'Decyl Glucoside: a mild cleansing agent\nPanthenol: provitamin B5, commonly used for conditioning',
 4.1, 71, FALSE, NOW() - INTERVAL 33 DAY),

(14, 3, 'Repair Conditioner',
 'A creamy conditioner that makes hair easier to comb.',
 349.00, 8, 'repair-conditioner.svg',
 'Aqua, Cetearyl Alcohol, Behentrimonium Chloride, Hydrolyzed Wheat Protein, Glycerin, Parfum',
 'Hydrolyzed Wheat Protein: commonly used to make hair feel stronger\nBehentrimonium Chloride: commonly used to reduce tangles',
 4.3, 66, FALSE, NOW() - INTERVAL 31 DAY),

(15, 3, 'Keratin Hair Mask',
 'A weekly deep-conditioning mask for soft, smooth-feeling hair.',
 499.00, 0, 'keratin-mask.svg',
 'Aqua, Cetearyl Alcohol, Hydrolyzed Keratin, Cocos Nucifera Oil, Glycerin, Parfum',
 'Hydrolyzed Keratin: a protein commonly used for a smoother feel\nCocos Nucifera Oil: coconut oil, commonly used to soften hair',
 4.6, 80, FALSE, NOW() - INTERVAL 7 DAY),

-- Personal Care
(16, 4, 'Shea Butter Body Lotion',
 'A nourishing body lotion for soft and comfortable skin.',
 379.00, 42, 'body-lotion.svg',
 'Aqua, Butyrospermum Parkii Butter, Glycerin, Cetearyl Alcohol, Tocopherol, Parfum',
 'Butyrospermum Parkii Butter: shea butter, commonly used to soften skin\nGlycerin: commonly used as a humectant to attract water',
 4.4, 88, FALSE, NOW() - INTERVAL 29 DAY),

(17, 4, 'Rose Shower Gel',
 'A refreshing shower gel with a light rose fragrance.',
 279.00, 65, 'rose-shower-gel.svg',
 'Aqua, Cocamidopropyl Betaine, Glycerin, Rosa Damascena Flower Water, Sodium Chloride, Parfum',
 'Rosa Damascena Flower Water: rose water, commonly used for fragrance\nCocamidopropyl Betaine: a mild cleansing agent',
 4.0, 45, FALSE, NOW() - INTERVAL 27 DAY),

(18, 4, 'Aloe Hand Cream',
 'A quick-absorbing hand cream that is easy to carry.',
 149.00, 80, 'aloe-hand-cream.svg',
 'Aqua, Aloe Barbadensis Leaf Juice, Glycerin, Cetearyl Alcohol, Dimethicone, Phenoxyethanol',
 'Aloe Barbadensis Leaf Juice: aloe vera, commonly used for a soothing feel\nDimethicone: commonly used to give a smooth feel',
 4.3, 52, FALSE, NOW() - INTERVAL 2 DAY),

(19, 4, 'Coffee Body Scrub',
 'A body scrub with fine coffee grounds for smoother-feeling skin.',
 399.00, 28, 'coffee-scrub.svg',
 'Coffea Arabica Seed Powder, Sucrose, Cocos Nucifera Oil, Butyrospermum Parkii Butter, Tocopherol',
 'Coffea Arabica Seed Powder: commonly used as a physical exfoliant\nCocos Nucifera Oil: coconut oil, commonly used to soften skin',
 4.5, 61, TRUE, NOW() - INTERVAL 1 DAY),

(20, 4, 'Mint Lip Balm',
 'A pocket-size lip balm with a cool mint feel.',
 129.00, 100, 'mint-lip-balm.svg',
 'Cera Alba, Butyrospermum Parkii Butter, Cocos Nucifera Oil, Mentha Piperita Oil, Tocopherol',
 'Cera Alba: beeswax, commonly used to seal in moisture\nMentha Piperita Oil: peppermint oil, commonly used for a cool feel',
 4.2, 97, FALSE, NOW() - INTERVAL 24 DAY);

INSERT INTO product_skin_types (product_id, skin_type) VALUES
(1, 'Normal'), (1, 'Oily'), (1, 'Dry'), (1, 'Combination'),
(2, 'Normal'), (2, 'Oily'), (2, 'Combination'),
(3, 'Oily'), (3, 'Combination'),
(4, 'Normal'), (4, 'Dry'),
(5, 'Normal'), (5, 'Oily'), (5, 'Dry'), (5, 'Combination'),
(6, 'Normal'), (6, 'Oily'), (6, 'Combination'),
(7, 'Normal'), (7, 'Oily'), (7, 'Combination'),
(8, 'Normal'), (8, 'Dry'), (8, 'Combination'),
(9, 'Normal'), (9, 'Oily'), (9, 'Dry'), (9, 'Combination'),
(10, 'Normal'), (10, 'Oily'), (10, 'Combination'),
(11, 'Normal'), (11, 'Oily'), (11, 'Dry'), (11, 'Combination'),
(12, 'Normal'), (12, 'Oily'), (12, 'Dry'), (12, 'Combination'),
(13, 'Normal'), (13, 'Oily'), (13, 'Dry'), (13, 'Combination'),
(14, 'Normal'), (14, 'Oily'), (14, 'Dry'), (14, 'Combination'),
(15, 'Normal'), (15, 'Oily'), (15, 'Dry'), (15, 'Combination'),
(16, 'Normal'), (16, 'Dry'),
(17, 'Normal'), (17, 'Oily'), (17, 'Combination'),
(18, 'Normal'), (18, 'Dry'), (18, 'Combination'),
(19, 'Normal'), (19, 'Oily'), (19, 'Combination'),
(20, 'Normal'), (20, 'Oily'), (20, 'Dry'), (20, 'Combination');

-- Sample orders: Best Sellers and the admin dashboard are calculated from these.
INSERT INTO orders
(order_id, user_id, customer_name, phone, delivery_address, total_amount, status, order_date) VALUES
(1, 1, 'Ananya Sharma', '9000000001', '12 Demo Street, Pune, Maharashtra 411001',   1397.00, 'Delivered', NOW() - INTERVAL 20 DAY),
(2, 2, 'Rahul Verma',   '9000000002', '45 Sample Road, Jaipur, Rajasthan 302001',   1455.00, 'Delivered', NOW() - INTERVAL 15 DAY),
(3, 1, 'Ananya Sharma', '9000000001', '12 Demo Street, Pune, Maharashtra 411001',   1697.00, 'Delivered', NOW() - INTERVAL 9 DAY),
(4, 1, 'Ananya Sharma', '9000000001', '12 Demo Street, Pune, Maharashtra 411001',   4794.00, 'Cancelled', NOW() - INTERVAL 6 DAY),
(5, 3, 'Meera Nair',    '9000000003', '7 Example Lane, Kochi, Kerala 682001',       1247.00, 'Shipped',   NOW() - INTERVAL 4 DAY),
(6, 2, 'Rahul Verma',   '9000000002', '45 Sample Road, Jaipur, Rajasthan 302001',   1577.00, 'Confirmed', NOW() - INTERVAL 2 DAY),
(7, 3, 'Meera Nair',    '9000000003', '7 Example Lane, Kochi, Kerala 682001',        898.00, 'Pending',   NOW() - INTERVAL 2 HOUR);

INSERT INTO order_items (order_id, product_id, product_name, price, quantity) VALUES
(1, 1,  'Vitamin C Radiance Serum',  599.00, 1),
(1, 7,  'Velvet Matte Lipstick',     399.00, 2),
(2, 7,  'Velvet Matte Lipstick',     399.00, 3),
(2, 20, 'Mint Lip Balm',             129.00, 2),
(3, 5,  'Daily Sunscreen SPF 50',    549.00, 2),
(3, 1,  'Vitamin C Radiance Serum',  599.00, 1),
(4, 8,  'Silk Finish Foundation',    799.00, 6),
(5, 12, 'Argan Smooth Hair Oil',     349.00, 2),
(5, 5,  'Daily Sunscreen SPF 50',    549.00, 1),
(6, 1,  'Vitamin C Radiance Serum',  599.00, 2),
(6, 16, 'Shea Butter Body Lotion',   379.00, 1),
(7, 7,  'Velvet Matte Lipstick',     399.00, 1),
(7, 3,  'Niacinamide Balance Serum', 499.00, 1);

INSERT INTO cart (user_id, product_id, quantity) VALUES
(1, 2, 1),
(1, 19, 2);

INSERT INTO wishlist (user_id, product_id) VALUES
(1, 4),
(1, 10);

SELECT 'GlowCart database created successfully' AS message;
