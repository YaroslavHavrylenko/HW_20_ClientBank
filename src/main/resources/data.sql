INSERT INTO customers (name, email, age, password, phone) VALUES
('Yaroslav Havrylenko', 'yaroslav@example.com', 45, 'password123', '+380671111111'),
('Max Korzh', 'max@example.com', 28, 'password123', '+380672222222'),
('Ivan Drone', 'ivan@example.com', 35, 'password123', '+380673333333'),
('Olena Kovalenko', 'olena@example.com', 31, 'password123', '+380674444444'),
('Petro Bondarenko', 'petro@example.com', 50, 'password123', '+380675555555'),
('Andrii Shevchenko', 'andrii@example.com', 40, 'password123', '+380676666666'),
('Iryna Melnyk', 'iryna@example.com', 27, 'password123', '+380677777777'),
('Oleh Tkachenko', 'oleh@example.com', 36, 'password123', '+380678888888'),
('Kateryna Dovzhenko', 'kateryna@example.com', 29, 'password123', '+380679999999'),
('Denys Marchenko', 'denys@example.com', 33, 'password123', '+380670000000');

INSERT INTO employers (name, address) VALUES
('Energo Solar LLC', 'Kyiv, Energy Street 10'),
('Oschad Bank', 'Lviv, Central Avenue 5'),
('Tech Grid Ukraine', 'Dnipro, Industrial Road 21'),
('Naftogaz Ukraine', 'Kyiv, Bohdana Khmelnytskoho St. 6'),
('Ukrenergo', 'Kyiv, Symona Petliury St. 25'),
('PrivatBank', 'Dnipro, Naberezhna Peremohy 30'),
('SoftServe', 'Lviv, Stryiska St. 200'),
('EPAM Ukraine', 'Kyiv, Amur Square 1'),
('DTEK Energy', 'Kyiv, Saksahanskoho St. 3'),
('Nova Poshta', 'Kyiv, Polyarna St. 15');

INSERT INTO customer_employers (customer_id, employer_id) VALUES
(1,1),(1,3),(1,5),
(2,2),(2,6),
(3,1),(3,2),(3,4),
(4,7),(4,8),
(5,9),
(6,5),(6,10),
(7,7),
(8,6),(8,9),
(9,8),
(10,10);

INSERT INTO accounts (number, balance, currency, customer_id) VALUES
('UA00000000000001', 15000.00, 'UAH', 1),
('US00000000000002', 1200.50, 'USD', 1),
('EU00000000000003', 900.00, 'EUR', 2),
('GB00000000000004', 450.00, 'GBP', 3),
('UA00000000000005', 20000.00, 'UAH', 4),
('US00000000000006', 500.00, 'USD', 4),
('EU00000000000007', 300.00, 'EUR', 5),
('GB00000000000008', 700.00, 'GBP', 6),
('UA00000000000009', 11000.00, 'UAH', 7),
('US00000000000010', 2500.00, 'USD', 8),
('EU00000000000011', 1300.00, 'EUR', 9),
('GB00000000000012', 800.00, 'GBP', 10),
('UA00000000000013', 5000.00, 'UAH', 2),
('US00000000000014', 750.00, 'USD', 3),
('EU00000000000015', 2200.00, 'EUR', 6);