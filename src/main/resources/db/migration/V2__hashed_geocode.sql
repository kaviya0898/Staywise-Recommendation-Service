CREATE TABLE geocoded_location (
    address_hash_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    address_hash VARCHAR(64) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_geocoded_location_hash UNIQUE (address_hash)
);