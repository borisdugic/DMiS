CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    CONSTRAINT uk_categories_name UNIQUE (name)
);

CREATE TABLE resources (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    inventory_code VARCHAR(50)  NOT NULL,
    description    VARCHAR(500),
    location       VARCHAR(150),
    capacity       INT,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    category_id    BIGINT       NOT NULL,
    version        BIGINT       NOT NULL DEFAULT 0,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6),
    CONSTRAINT uk_resources_inventory_code UNIQUE (inventory_code),
    CONSTRAINT fk_resources_category FOREIGN KEY (category_id) REFERENCES categories (id)
);
