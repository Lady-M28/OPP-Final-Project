CREATE DATABASE IF NOT EXISTS ride_delivery_system;
USE ride_delivery_system;


CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    user_type ENUM('CUSTOMER', 'DRIVER') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE customers (
    user_id BIGINT PRIMARY KEY,
    wallet DOUBLE DEFAULT 0.0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


CREATE TABLE drivers (
    user_id BIGINT PRIMARY KEY,
    vehicle_plate VARCHAR(20) UNIQUE NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    rating DOUBLE DEFAULT 0.0,
    total_trips INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


CREATE TABLE trips (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    driver_id BIGINT,
    pickup_location VARCHAR(255) NOT NULL,
    destination VARCHAR(255) NOT NULL,
    fare DOUBLE NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    trip_type ENUM('RIDE', 'DELIVERY') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(user_id),
    FOREIGN KEY (driver_id) REFERENCES drivers(user_id)
);


CREATE TABLE rides (
    trip_id BIGINT PRIMARY KEY,
    passenger_count INT NOT NULL,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);


CREATE TABLE deliveries (
    trip_id BIGINT PRIMARY KEY,
    item_description VARCHAR(255) NOT NULL,
    recipient_phone VARCHAR(20) NOT NULL,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);


CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    amount DOUBLE NOT NULL,
    method VARCHAR(50) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);


CREATE TABLE ratings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    stars INT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);


INSERT INTO users (name, phone, password, user_type) VALUES
('Astou Customer', '1234567890', 'pass123', 'CUSTOMER'),
(' Habib Driver', '0987654321', 'pass123', 'DRIVER'),
('Mata Customer', '1112223333', 'pass123', 'CUSTOMER'),
('Aliou Driver', '4445556666', 'pass123', 'DRIVER');

INSERT INTO customers (user_id, wallet) VALUES
(1, 1000.0),
(3, 500.0);

INSERT INTO drivers (user_id, vehicle_plate, is_available, rating) VALUES
(2, 'ABC-123', TRUE, 4.5),
(4, 'XYZ-789', TRUE, 4.8);
