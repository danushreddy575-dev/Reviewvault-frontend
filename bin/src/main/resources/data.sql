-- Seed admin user (password: admin123)
INSERT INTO users (username, email, password, full_name, role, enabled, created_at)
VALUES ('admin', 'admin@reviewvault.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWa', 'Admin User', 'ROLE_ADMIN', TRUE, CURRENT_TIMESTAMP);

-- Seed regular user (password: user123)
INSERT INTO users (username, email, password, full_name, role, enabled, created_at)
VALUES ('johndoe', 'john@example.com', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQs4py9yCMPJGDkGSNELbL6qRFWi9K', 'John Doe', 'ROLE_USER', TRUE, CURRENT_TIMESTAMP);

-- Seed reviews
INSERT INTO reviews (product_id, user_id, title, content, rating, status, created_at, updated_at)
VALUES (1, 2, 'Excellent headphones!', 'Outstanding noise cancellation and crystal-clear audio. Battery life is incredible — easily lasts two full workdays.', 5, 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO reviews (product_id, user_id, title, content, rating, status, created_at, updated_at)
VALUES (2, 2, 'Great smart hub', 'Setup was a breeze and it works flawlessly with all my devices. The app is intuitive and responsive.', 4, 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO reviews (product_id, user_id, title, content, rating, status, created_at, updated_at)
VALUES (1, 2, 'Pending review example', 'Just submitted this review — waiting for admin approval before it goes live.', 3, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
