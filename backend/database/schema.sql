-- ==========================================================================
-- StyleSync – AI Fashion Assistant
-- MySQL 8 Database Schema (matches Spring Data JPA Entities)
-- ==========================================================================

CREATE DATABASE IF NOT EXISTS stylesync_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE stylesync_db;

-- 1. Roles
CREATE TABLE IF NOT EXISTS roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 2. Users
CREATE TABLE IF NOT EXISTS users (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name              VARCHAR(120) NOT NULL,
    email                  VARCHAR(150) NOT NULL UNIQUE,
    password               VARCHAR(255) NOT NULL,
    active                 BOOLEAN      NOT NULL DEFAULT TRUE,
    location               VARCHAR(120),
    bio                    VARCHAR(500),
    style_preference       VARCHAR(60)  DEFAULT 'Quiet Luxury',
    body_shape             VARCHAR(40),
    preferred_palette      VARCHAR(255) DEFAULT 'Cream,Beige,Black,White',
    size_top               VARCHAR(20),
    size_bottom            VARCHAR(20),
    size_shoe              VARCHAR(20),
    avatar_path            VARCHAR(500),
    notify_daily_look      BOOLEAN      NOT NULL DEFAULT TRUE,
    notify_weather_alerts  BOOLEAN      NOT NULL DEFAULT TRUE,
    notify_weekly_digest   BOOLEAN      NOT NULL DEFAULT FALSE,
    notify_new_collections BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Join table: user_roles
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Categories
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL UNIQUE,
    description VARCHAR(300),
    icon        VARCHAR(60)  DEFAULT 'bi-tag',
    color_hex   VARCHAR(20)  DEFAULT '#141210',
    status      VARCHAR(20)  NOT NULL DEFAULT 'Active',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. Wardrobe Items
CREATE TABLE IF NOT EXISTS wardrobe_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT         NOT NULL,
    category_id BIGINT         NOT NULL,
    name        VARCHAR(150)   NOT NULL,
    brand       VARCHAR(100),
    color       VARCHAR(50)    NOT NULL,
    color_hex   VARCHAR(20)    DEFAULT '#D8C8B2',
    season      VARCHAR(40)    NOT NULL DEFAULT 'All Season',
    occasion    VARCHAR(50)    DEFAULT 'Casual',
    size        VARCHAR(25),
    price       DECIMAL(10, 2) DEFAULT 0.00,
    wear_count  INT            NOT NULL DEFAULT 0,
    notes       VARCHAR(600),
    image_path  VARCHAR(500),
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_wardrobe_user (user_id),
    INDEX idx_wardrobe_category (category_id),
    CONSTRAINT fk_wardrobe_user     FOREIGN KEY (user_id)     REFERENCES users (id)      ON DELETE CASCADE,
    CONSTRAINT fk_wardrobe_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Outfits
CREATE TABLE IF NOT EXISTS outfits (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(150) NOT NULL,
    occasion       VARCHAR(50)  NOT NULL,
    style          VARCHAR(60)  NOT NULL,
    season         VARCHAR(40)  NOT NULL DEFAULT 'All Season',
    dominant_color VARCHAR(50)  DEFAULT 'Beige',
    palette        VARCHAR(255) DEFAULT '#E8DFD3,#FFFFFF,#141210',
    weather_note   VARCHAR(100) DEFAULT '18°C · Mild & Clear',
    match_score    INT          NOT NULL DEFAULT 92,
    featured       BOOLEAN      NOT NULL DEFAULT FALSE,
    status         VARCHAR(20)  NOT NULL DEFAULT 'Published',
    items_list     VARCHAR(1000),
    notes          VARCHAR(800),
    image_path     VARCHAR(500),
    created_by_id  BIGINT,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_outfits_occasion (occasion),
    INDEX idx_outfits_status (status),
    CONSTRAINT fk_outfit_creator FOREIGN KEY (created_by_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Outfit Recommendations (History)
CREATE TABLE IF NOT EXISTS outfit_recommendations (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id            BIGINT      NOT NULL,
    outfit_id          BIGINT      NOT NULL,
    requested_occasion VARCHAR(60),
    requested_style    VARCHAR(60),
    requested_color    VARCHAR(50),
    requested_season   VARCHAR(40),
    match_score        INT         NOT NULL,
    reasoning          VARCHAR(600),
    engine_source      VARCHAR(30) NOT NULL DEFAULT 'RULE_BASED',
    created_at         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_rec_user (user_id),
    CONSTRAINT fk_recommendation_user   FOREIGN KEY (user_id)   REFERENCES users (id)   ON DELETE CASCADE,
    CONSTRAINT fk_recommendation_outfit FOREIGN KEY (outfit_id) REFERENCES outfits (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Favorites
CREATE TABLE IF NOT EXISTS favorites (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT   NOT NULL,
    outfit_id  BIGINT   NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_favorite_user_outfit (user_id, outfit_id),
    CONSTRAINT fk_favorite_user   FOREIGN KEY (user_id)   REFERENCES users (id)   ON DELETE CASCADE,
    CONSTRAINT fk_favorite_outfit FOREIGN KEY (outfit_id) REFERENCES outfits (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 8. Outfit Plans (Daily & Weekly Calendar)
CREATE TABLE IF NOT EXISTS outfit_plans (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL,
    outfit_id   BIGINT      NOT NULL,
    plan_date   DATE        NOT NULL,
    day_of_week VARCHAR(20) NOT NULL,
    occasion    VARCHAR(50),
    notes       VARCHAR(400),
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plan_user_date (user_id, plan_date),
    CONSTRAINT fk_plan_user   FOREIGN KEY (user_id)   REFERENCES users (id)   ON DELETE CASCADE,
    CONSTRAINT fk_plan_outfit FOREIGN KEY (outfit_id) REFERENCES outfits (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Seed initial roles (DataInitializer also handles this automatically on boot)
INSERT IGNORE INTO roles (name) VALUES ('ROLE_USER'), ('ROLE_ADMIN');
