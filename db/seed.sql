-- ============================================================
-- JanathulFrathoseMart - seed data
-- All demo passwords are "Password@123" (BCrypt hashed below).
-- Only inserted automatically when the users table is empty.
-- ============================================================

-- Users ------------------------------------------------------
-- admin / sellers / buyers. BCrypt hashes of "Password@123".
INSERT INTO users (id, name, email, password_hash, role) VALUES
  (1, 'Platform Admin',    'admin@janathulfrathose.com',     '$2a$10$heK.AdIQZyb4nymgUK/ZvuqZEQIGVKDAAAj2U71R.uO6da0SRQOOK', 'ADMIN'),
  (2, 'Ravi Kumar',        'seller1@janathulfrathose.com',   '$2a$10$QUzj2Vs4z5CR.nhSsj90aumTpBu854FOoaZU5xaLYIYGtKR8JvPAK', 'SELLER'),
  (3, 'Priya Sharma',      'seller2@janathulfrathose.com',   '$2a$10$y55pHNgnynvZs2uBVguz6.3z1K/6Jx3T1jQ6fZtZteKwU5Jocd9nO', 'SELLER'),
  (4, 'Arjun Nair',        'seller3@janathulfrathose.com',   '$2a$10$5qvfRiQuLj6md9nz5G0ZhurUxTndlOk.6vubQeTBW60BndPyS.ICy', 'SELLER'),
  (5, 'Meera Pillai',      'buyer1@janathulfrathose.com',    '$2a$10$MqRufpjRljw45RbIKq.HYu6hp.NjIbiQ/q853aHCDCE7TMu1ScM1.', 'BUYER'),
  (6, 'Sana Khan',         'buyer2@janathulfrathose.com',    '$2a$10$jusbBgP/yhN800rnvUJqNe6CuihUootDEZYImhBULy.YJvn8Haj16', 'BUYER'),
  (7, 'Vikram Rao',        'buyer3@janathulfrathose.com',    '$2a$10$xP28zE/zwlt1z/0nyI6Pw.1ujxRjxy/6uQWRwXT5XuoS.kkrMwDHe', 'BUYER'),
  (8, 'Divya Menon',       'buyer4@janathulfrathose.com',    '$2a$10$aP6JxpzZ.PshIYIpRDcoUesseAS8bTR5MBi4HTe/khObHH8E4kXa2', 'BUYER');

-- Products ---------------------------------------------------
INSERT INTO products (id, seller_id, name, description, price, stock_qty, category, image_url) VALUES
  (1,  2, 'Wireless Earbuds',    'Bluetooth 5.3 earbuds with noise isolation and 24h battery life.', 12.99, 25, 'Electronics', 'https://picsum.photos/seed/earbuds/400/300'),
  (2,  2, 'Smart Watch',         'Fitness smartwatch with heart-rate monitor, GPS and 7-day battery.', 49.99, 15, 'Electronics', 'https://picsum.photos/seed/smartwatch/400/300'),
  (3,  2, 'Bluetooth Speaker',   'Compact portable speaker with punchy bass and IPX5 rating.', 24.50, 30, 'Electronics', 'https://picsum.photos/seed/speaker/400/300'),
  (4,  2, 'USB-C Hub',           '7-in-1 USB-C hub with HDMI, SD card and fast-charge passthrough.', 18.00, 40, 'Electronics', 'https://picsum.photos/seed/hub/400/300'),
  (5,  2, 'Men''s Cotton T-Shirt','Soft 100% cotton crew-neck t-shirt, pre-shrunk. Sizes S-XXL.', 9.99, 50, 'Fashion', 'https://picsum.photos/seed/tshirt/400/300'),
  (6,  2, 'Women''s Kurta',      'Breathable rayon kurta with embroidered neckline.', 15.75, 35, 'Fashion', 'https://picsum.photos/seed/kurta/400/300'),

  (7,  3, 'Java Programming',    'Comprehensive guide to modern Java, JDK 17 edition.', 42.00, 20, 'Books & Stationery', 'https://picsum.photos/seed/javabook/400/300'),
  (8,  3, 'Clean Code',          'A handbook of agile software craftsmanship.', 38.00, 18, 'Books & Stationery', 'https://picsum.photos/seed/cleancode/400/300'),
  (9,  3, 'DSA Handbook',        'Data structures and algorithms with solved examples.', 28.50, 12, 'Books & Stationery', 'https://picsum.photos/seed/dsabook/400/300'),
  (10, 3, 'SQL in Easy Steps',   'Learn SQL with hands-on exercises for beginners.', 19.99, 22, 'Books & Stationery', 'https://picsum.photos/seed/sqlbook/400/300'),
  (11, 3, 'Leather Wallet',      'Genuine leather bifold wallet with RFID protection.', 14.99, 30, 'Fashion', 'https://picsum.photos/seed/wallet/400/300'),
  (12, 3, 'Sunglasses',          'Polarised aviator sunglasses with UV400 lens.', 12.50, 28, 'Fashion', 'https://picsum.photos/seed/sunglasses/400/300'),
  (13, 3, 'Urban Backpack',      'Water-resistant 25L backpack with laptop sleeve.', 32.00, 16, 'Fashion', 'https://picsum.photos/seed/backpack/400/300'),
  (20, 3, 'Vitamin C Face Serum','Brightening serum with vitamin C and hyaluronic acid.', 11.75, 40, 'Beauty', 'https://picsum.photos/seed/serum/400/300'),
  (21, 3, 'Argan Hair Oil',      'Cold-pressed argan oil for frizz-free, nourished hair.', 9.90, 36, 'Beauty', 'https://picsum.photos/seed/hairoil/400/300'),
  (22, 3, 'Shea Lip Balm',       'Moisturising shea butter lip balm, 3-pack.', 4.50, 60, 'Beauty', 'https://picsum.photos/seed/lipbalm/400/300'),

  (14, 4, 'LED Desk Lamp',       'Dimmable LED lamp with USB port and touch control.', 21.99, 26, 'Home & Kitchen', 'https://picsum.photos/seed/lamp/400/300'),
  (15, 4, 'Ceramic Mug Set',     'Set of 4 ceramic mugs, 350ml each.', 13.25, 20, 'Home & Kitchen', 'https://picsum.photos/seed/mugs/400/300'),
  (16, 4, 'Cushion Cover',       'Soft velvet cushion cover, 45x45cm, set of 2.', 8.75, 33, 'Home & Kitchen', 'https://picsum.photos/seed/cushion/400/300'),
  (17, 4, 'Yoga Mat',            '6mm non-slip TPE yoga mat with carry strap.', 17.99, 24, 'Sports & Outdoors', 'https://picsum.photos/seed/yogamat/400/300'),
  (18, 4, 'Skipping Rope',       'Adjustable speed rope with ball bearings.', 6.50, 45, 'Sports & Outdoors', 'https://picsum.photos/seed/rope/400/300'),
  (19, 4, 'Dumbbell Set',        'Cast iron dumbbells, pair, 2 x 5 kg.', 28.00, 10, 'Sports & Outdoors', 'https://picsum.photos/seed/dumbbells/400/300'),
  (23, 4, 'Gel Pens (5 pack)',   'Smooth-writing gel pens, 0.5mm, assorted colours.', 7.25, 55, 'Books & Stationery', 'https://picsum.photos/seed/pens/400/300'),
  (24, 4, 'A5 Notebook',         '160-page ruled A5 notebook, hard cover.', 4.99, 70, 'Books & Stationery', 'https://picsum.photos/seed/notebook/400/300');

-- Orders -----------------------------------------------------
INSERT INTO orders (id, buyer_id, status, total_amount, created_at) VALUES
  (1, 5, 'DELIVERED', 67.98, DATEADD('DAY', -18, CURRENT_TIMESTAMP)),
  (2, 6, 'DELIVERED', 52.00, DATEADD('DAY', -14, CURRENT_TIMESTAMP)),
  (3, 5, 'DELIVERED', 49.99, DATEADD('DAY', -9,  CURRENT_TIMESTAMP)),
  (4, 7, 'DELIVERED', 46.97, DATEADD('DAY', -6,  CURRENT_TIMESTAMP)),
  (5, 8, 'PENDING',   26.48, DATEADD('DAY', -2,  CURRENT_TIMESTAMP)),
  (6, 6, 'SHIPPED',   39.98, DATEADD('DAY', -1,  CURRENT_TIMESTAMP));

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
  (1, 1, 2, 12.99),
  (1, 7, 1, 42.00),
  (2, 9, 1, 28.50),
  (2, 20, 2, 11.75),
  (3, 2, 1, 49.99),
  (4, 13, 1, 32.00),
  (4, 24, 3, 4.99),
  (5, 5, 2, 9.99),
  (5, 18, 1, 6.50),
  (6, 14, 1, 21.99),
  (6, 17, 1, 17.99);

-- Reviews (only buyers on delivered orders) ------------------
INSERT INTO reviews (product_id, user_id, rating, comment, created_at) VALUES
  (1,  5, 5, 'Crisp sound and great battery life. Value for money!', DATEADD('DAY', -16, CURRENT_TIMESTAMP)),
  (7,  5, 4, 'Very helpful for my Java coursework, well structured.', DATEADD('DAY', -16, CURRENT_TIMESTAMP)),
  (9,  6, 5, 'The DSA examples are super clear. Highly recommended.', DATEADD('DAY', -12, CURRENT_TIMESTAMP)),
  (20, 6, 4, 'Skin feels fresher after two weeks of use.', DATEADD('DAY', -12, CURRENT_TIMESTAMP)),
  (2,  5, 4, 'Good watch, step tracking is accurate.', DATEADD('DAY', -7, CURRENT_TIMESTAMP)),
  (13, 7, 5, 'Spacious and comfortable straps.', DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
  (24, 7, 4, 'Good quality paper, no bleed through.', DATEADD('DAY', -4, CURRENT_TIMESTAMP));

-- Reset identity sequences so future inserts pick up correctly
ALTER TABLE users        ALTER COLUMN id RESTART WITH 100;
ALTER TABLE products     ALTER COLUMN id RESTART WITH 100;
ALTER TABLE orders       ALTER COLUMN id RESTART WITH 100;
ALTER TABLE order_items  ALTER COLUMN id RESTART WITH 100;
ALTER TABLE cart_items   ALTER COLUMN id RESTART WITH 100;
ALTER TABLE reviews      ALTER COLUMN id RESTART WITH 100;
ALTER TABLE wishlist_items ALTER COLUMN id RESTART WITH 100;