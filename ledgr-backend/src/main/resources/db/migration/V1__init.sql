-- Initial schema matching the JPA entity definitions.
-- Hibernate validate mode checks column presence and type compatibility;
-- BIGSERIAL is bigint underneath, which Hibernate maps to Long @Id fields.

CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(255)             NOT NULL,
    email      VARCHAR(255)             NOT NULL,
    password   VARCHAR(255)             NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_users_email UNIQUE (email)
);

-- user_id is nullable: NULL for system-seeded categories, non-null for user-created ones.
CREATE TABLE categories (
    id      BIGSERIAL    PRIMARY KEY,
    name    VARCHAR(255) NOT NULL,
    icon    VARCHAR(255) NOT NULL,
    color   VARCHAR(255) NOT NULL,
    type    VARCHAR(255) NOT NULL,
    user_id BIGINT
);

CREATE TABLE transactions (
    id          BIGSERIAL      PRIMARY KEY,
    user_id     BIGINT         NOT NULL,
    category_id BIGINT         NOT NULL,
    amount      NUMERIC(10, 2) NOT NULL,
    type        VARCHAR(255)   NOT NULL,
    description VARCHAR(255),
    tx_date     DATE           NOT NULL
);

CREATE TABLE budgets (
    id           BIGSERIAL      PRIMARY KEY,
    user_id      BIGINT         NOT NULL,
    category_id  BIGINT         NOT NULL,
    limit_amount NUMERIC(10, 2) NOT NULL,
    budget_month INTEGER        NOT NULL,
    budget_year  INTEGER        NOT NULL,
    CONSTRAINT uq_budgets_user_category_month_year UNIQUE (user_id, category_id, budget_month, budget_year)
);

CREATE TABLE recurring_transactions (
    id           BIGSERIAL      PRIMARY KEY,
    user_id      BIGINT         NOT NULL,
    category_id  BIGINT         NOT NULL,
    amount       NUMERIC(10, 2) NOT NULL,
    type         VARCHAR(255)   NOT NULL,
    description  VARCHAR(255),
    day_of_month INTEGER        NOT NULL,
    active       BOOLEAN        NOT NULL
);

CREATE TABLE recurring_generation_logs (
    id           BIGSERIAL                PRIMARY KEY,
    user_id      BIGINT                   NOT NULL,
    period_month INTEGER                  NOT NULL,
    period_year  INTEGER                  NOT NULL,
    generated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_recurring_gen_logs_user_month_year UNIQUE (user_id, period_month, period_year)
);
