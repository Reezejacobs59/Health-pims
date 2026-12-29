-- =====================================================================


DROP DATABASE IF EXISTS healthfirst_pims;
CREATE DATABASE healthfirst_pims CHARACTER SET utf8mb4;
USE healthfirst_pims;

-- ---------------------------------------------------------------------
-- Table 1: users - login credentials and roles
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('Admin', 'Cashier') NOT NULL,
    full_name  VARCHAR(100) NOT NULL
);

-- ---------------------------------------------------------------------
-- Table 2: suppliers - medicine supplier information
-- ---------------------------------------------------------------------
CREATE TABLE suppliers (
    supplier_id     INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    contact_person  VARCHAR(100),
    phone           VARCHAR(20),
    email           VARCHAR(100),
    address         TEXT
);

-- ---------------------------------------------------------------------
-- Table 3: medicines - the core inventory table
-- ---------------------------------------------------------------------
CREATE TABLE medicines (
    medicine_id        INT AUTO_INCREMENT PRIMARY KEY,
    name               VARCHAR(150) NOT NULL,
    company            VARCHAR(100),
    medicine_type      VARCHAR(50),   -- Tablet, Capsule, Syrup, Injection, Cream
    price              DECIMAL(10,2) NOT NULL,
    quantity_in_stock  INT NOT NULL DEFAULT 0,
    reorder_level      INT NOT NULL DEFAULT 10,
    expiry_date        DATE NOT NULL,
    supplier_id        INT,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
        ON DELETE SET NULL ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Table 4: sales - header information for each transaction
-- ---------------------------------------------------------------------
CREATE TABLE sales (
    sale_id       INT AUTO_INCREMENT PRIMARY KEY,
    sale_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount  DECIMAL(10,2) NOT NULL,
    user_id       INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Table 5: sale_items - line items for each sale (normalized)
-- ---------------------------------------------------------------------
CREATE TABLE sale_items (
    sale_item_id   INT AUTO_INCREMENT PRIMARY KEY,
    sale_id        INT NOT NULL,
    medicine_id    INT NOT NULL,
    quantity_sold  INT NOT NULL,
    price_at_sale  DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- =====================================================================
--  SAMPLE DATA
-- =====================================================================

-- Passwords.
-- Admin  : admin / admin123
-- Cashier: cashier / cash123
INSERT INTO users (username, password, role, full_name) VALUES
('admin',   'admin123', 'Admin',   'Baden Admin'),
('cashier', 'cash123',  'Cashier', 'Jasmine Cashier');

INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
('MediSupply SA', 'Alicia Barnes', '011-555-0101', 'alicia@medisupply.co.za', '12 Voortrekker Rd, Johannesburg'),
('PharmaDirect', 'Lamese Gibbs', '021-555-0202',
 'lamese@pharmadirect.co.za', '45 Main Rd, Cape Town'),
('CureLine Distributors', 'Caleb Jacobs', '031-555-0303', 'caleb@cureline.co.za', '8 Umbilo Rd, Durban');

INSERT INTO medicines (name, company, medicine_type, price, quantity_in_stock, reorder_level, expiry_date, supplier_id) VALUES
('Paracetamol 500mg',   'Adcock Ingram', 'Tablet',    25.50, 200, 30, '2027-06-30', 1),
('Amoxicillin 250mg',   'Aspen Pharma',  'Capsule',   65.00,  80, 20, '2026-12-15', 1),
('Cough Syrup 100ml',   'Sandoz',        'Syrup',     45.75,  40, 15, '2026-09-20', 2),
('Insulin Injection',   'Novo Nordisk',  'Injection', 320.00, 25, 10, '2026-10-05', 2),
('Hydrocortisone Cream','GSK',           'Cream',     58.00,  15,  5, '2027-01-10', 3),
('Ibuprofen 400mg',     'Adcock Ingram', 'Tablet',    32.00,  10, 25, '2026-09-25', 1),
('Vitamin C 1000mg',    'Pharma Dynamics','Tablet',   40.00, 150, 30, '2027-03-01', 3),
('Antacid Suspension',  'Sandoz',        'Syrup',     38.50,   8, 10, '2026-09-18', 2);
