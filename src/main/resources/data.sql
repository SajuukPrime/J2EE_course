
-- default password '123456'

INSERT INTO users (username, password, enabled) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', true),
('player1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', true),
('player2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', true)
ON CONFLICT (username) DO NOTHING;

INSERT INTO authorities (username, authority) VALUES 
('admin', 'ROLE_USER'),
('player1', 'ROLE_USER'),
('player2', 'ROLE_USER')
ON CONFLICT (username, authority) DO NOTHING;