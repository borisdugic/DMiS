-- Modul catalog: kategorije i resursi.
CREATE TABLE categories (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  DATETIME,
    updated_at  DATETIME,
    created_by  VARCHAR(50),
    updated_by  VARCHAR(50),
    CONSTRAINT uq_categories_name UNIQUE (name)
);

CREATE TABLE resources (
    id             BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(150)  NOT NULL,
    inventory_code VARCHAR(50)   NOT NULL,
    description    VARCHAR(1000),
    location       VARCHAR(150),
    capacity       INT,
    active         BOOLEAN       NOT NULL DEFAULT TRUE,
    category_id    BIGINT        NOT NULL,
    version        BIGINT        NOT NULL DEFAULT 0,
    created_at     DATETIME,
    updated_at     DATETIME,
    created_by     VARCHAR(50),
    updated_by     VARCHAR(50),
    CONSTRAINT uq_resources_inventory_code UNIQUE (inventory_code),
    CONSTRAINT fk_resources_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

CREATE INDEX idx_resources_active ON resources (active);
