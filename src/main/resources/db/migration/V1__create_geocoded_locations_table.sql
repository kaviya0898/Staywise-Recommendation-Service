CREATE TABLE geocoded_locations (
    location_id BIGINT NOT NULL AUTO_INCREMENT,
    search_text VARCHAR(255) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (location_id),

    UNIQUE KEY uk_search_text (search_text)
);