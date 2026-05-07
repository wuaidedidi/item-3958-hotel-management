DROP TABLE IF EXISTS consumption_record;
DROP TABLE IF EXISTS renewal_record;
DROP TABLE IF EXISTS check_in_record;
DROP TABLE IF EXISTS price_adjustment;
DROP TABLE IF EXISTS room;
DROP TABLE IF EXISTS room_type;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE room_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    photo_url VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    capacity INT NOT NULL DEFAULT 2,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL UNIQUE,
    room_type_id BIGINT NOT NULL,
    floor INT,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_room_type FOREIGN KEY (room_type_id) REFERENCES room_type(id)
);

CREATE TABLE price_adjustment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_type_id BIGINT NOT NULL,
    old_price DECIMAL(10,2) NOT NULL,
    new_price DECIMAL(10,2) NOT NULL,
    reason VARCHAR(255),
    operator VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_price_room_type FOREIGN KEY (room_type_id) REFERENCES room_type(id)
);

CREATE TABLE check_in_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    guest_name VARCHAR(50) NOT NULL,
    id_card VARCHAR(18) NOT NULL,
    phone VARCHAR(20),
    room_id BIGINT NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    room_type_name VARCHAR(50),
    check_in_price DECIMAL(10,2) NOT NULL,
    planned_days INT NOT NULL,
    deposit DECIMAL(10,2) NOT NULL,
    deposit_balance DECIMAL(10,2) NOT NULL,
    check_in_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expected_checkout_time DATETIME NOT NULL,
    actual_checkout_time DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'CHECKED_IN',
    total_consumption DECIMAL(10,2) NOT NULL DEFAULT 0,
    refund_amount DECIMAL(10,2),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_check_in_room FOREIGN KEY (room_id) REFERENCES room(id)
);

CREATE TABLE renewal_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_in_id BIGINT NOT NULL,
    extra_days INT NOT NULL,
    extra_deposit DECIMAL(10,2) NOT NULL DEFAULT 0,
    new_expected_checkout_time DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_renewal_check_in FOREIGN KEY (check_in_id) REFERENCES check_in_record(id)
);

CREATE TABLE consumption_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_in_id BIGINT NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    amount DECIMAL(10,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_consumption_check_in FOREIGN KEY (check_in_id) REFERENCES check_in_record(id)
);
