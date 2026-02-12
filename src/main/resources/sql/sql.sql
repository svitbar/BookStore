INSERT INTO USERS (email, password, username, role)
VALUES ('john.doe@email.com', '$2a$10$6QQuEeE0N6fBjY3DPKdCr.WSwARd8SWii9z/X/UR3n8K.y/qlq/f.', 'john1998', 'ROLE_EMPLOYEE'),
       ('jane.smith@email.com', '$2a$10$w1aiVBOhfswG/mN2S6ttkOqdpnuSJ.LB/ZmJpH.mn8DdhMH7p2PNW', 'janniesm', 'ROLE_ADMIN'),
       ('bob.jones@email.com', '$2a$10$Fo9hI7Yq.BQJNgzXl/9W9uNTuR0sZdg3SMBzT/DxdU5GmqpWxX.Di', '12bones', 'ROLE_EMPLOYEE'),
       ('alice.white@email.com', '$2a$10$N5V64Xok4iKE7PARku84rOrfgKEwjs1KmRp8H78jDIIx.DuOnWgCa', 'alice_wonderland', 'ROLE_CLIENT'),
       ('mike.wilson@email.com', '$2a$10$FDfDfhsy6/inTIx9z1JE0u.vWhwSpubzUJN64wIeWDwxtBnHGLqYC', 'drWilson', 'ROLE_CLIENT'),
       ('tom.jenkins@email.com', 'pass4321', 'tommy34678', 'ROLE_CLIENT'),
       ('lisa.taylor@email.com', '$2a$10$EttL50ojklVgEMPNMfca1ucO3XWzy8B4soSeiR4VIrGwysEqqduV.', 'lalisa', 'ROLE_CLIENT'),
       ('david.wright@email.com', '$2a$10$kf4yDS4B6Q7kiwrhxfdeteWsn1cg90Z6MFpOOhsR0VYM5ebSwxnai', 'david!right', 'ROLE_CLIENT'),
       ('emily.harris@email.com', '$2a$10$PfdmuEI.XjVfewvN/iZfz.3hULg7w/6JJzmKBP/prwetYNRJAiJhO', 'harrisem1', 'ROLE_CLIENT');
--       pass321
--       abc456
--       qwerty789
--       secret567
--       mypassword
--       pass4321
--       securepwd
--       access123
--       1234abcd
INSERT INTO BOOKS (name, genre, age_group, price, publication_date, author, number_of_pages,description, language)
VALUES ('The Hidden Treasure', 'Adventure', 'ADULT', 24.99, '2018-05-15', 'Emily White', 400, 'An enthralling adventure of discovery', 'ENGLISH'),
       ('Echoes of Eternity', 'Fantasy', 'TEEN', 16.50, '2011-01-15', 'Daniel Black', 350, 'A spellbinding tale of magic and destiny', 'ENGLISH'),
       ('Whispers in the Shadows', 'Mystery', 'ADULT', 29.95, '2018-08-11', 'Sophia Green', 450, 'A gripping mystery that keeps you guessing', 'ENGLISH'),
       ('The Starlight Sonata', 'Romance', 'ADULT', 21.75, '2011-05-15', 'Michael Rose', 320, 'A beautiful journey of love and passion', 'ENGLISH'),
       ('Beyond the Horizon', 'Science Fiction', 'CHILD', 18.99, '2004-05-15', 'Alex Carter', 280, 'An epic sci-fi adventure beyond the stars', 'ENGLISH'),
       ('Dancing with Shadows', 'Thriller', 'ADULT', 26.50, '2015-05-15', 'Olivia Smith', 380, 'A thrilling tale of danger and intrigue', 'ENGLISH'),
       ('Voices in the Wind', 'Historical Fiction', 'ADULT', 32.00, '2017-05-15', 'William Turner', 500, 'A compelling journey through time', 'ENGLISH'),
       ('Serenade of Souls', 'Fantasy', 'TEEN', 15.99, '2013-05-15', 'Isabella Reed', 330, 'A magical fantasy filled with wonder', 'ENGLISH'),
       ('Silent Whispers', 'Mystery', 'ADULT', 27.50, '2021-05-15', 'Benjamin Hall', 420, 'A mystery that keeps you on the edge', 'ENGLISH'),
       ('Whirlwind Romance', 'Romance', 'OTHER', 23.25, '2022-05-15', 'Emma Turner', 360, 'A romance that sweeps you off your feet', 'ENGLISH');

INSERT INTO CLIENT_PROFILES (blocked, balance, user_id)
VALUES (false, 312.23, 4),
       (true, 34.45, 5),
       (false, 123.4, 6),
       (false, 124.55, 7),
       (true, 1.4, 8),
       (false, 100.0, 9);

INSERT INTO CARTS (user_id)
VALUES (4),
       (5),
       (6),
       (7),
       (8),
       (9);

INSERT INTO ORDERS (client_id, employee_id, order_status, order_date, total_price)
VALUES (4, NULL, 'PENDING', CURRENT_TIMESTAMP, 19.99),
       (4, 1, 'PENDING', CURRENT_TIMESTAMP, 45.50),
       (5, NULL, 'PENDING', CURRENT_TIMESTAMP, 300.00),
       (6, 1, 'PENDING', CURRENT_TIMESTAMP, 75.25),
       (7, 3, 'PENDING', CURRENT_TIMESTAMP, 15.00),
       (8, NULL, 'PENDING', CURRENT_TIMESTAMP, 220.99),
       (9, NULL, 'PENDING', CURRENT_TIMESTAMP, 64.49),
      (6, NULL, 'PENDING', CURRENT_TIMESTAMP, 75.25),
      (7, NULL, 'PENDING', CURRENT_TIMESTAMP, 15.00),
      (8, NULL, 'PENDING', CURRENT_TIMESTAMP, 220.99),
      (9, 3, 'PENDING', CURRENT_TIMESTAMP, 64.49);

