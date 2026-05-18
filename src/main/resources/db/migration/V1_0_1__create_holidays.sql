CREATE TABLE IF NOT EXISTS holidays (
    id           BIGSERIAL PRIMARY KEY,
    country_code VARCHAR(10)  NOT NULL,
    date         DATE         NOT NULL,
    name         VARCHAR(255) NOT NULL
);
