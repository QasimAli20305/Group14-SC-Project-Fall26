CREATE TABLE location (
    location_id  INT AUTO_INCREMENT PRIMARY KEY,
    city         VARCHAR(100) NOT NULL,
    neighborhood VARCHAR(100),
    province     VARCHAR(100),
    postal_code  VARCHAR(20),
    latitude     DECIMAL(9,6),
    longitude    DECIMAL(9,6)
);
