-- V1: Criação da tabela de usuários
-- Flyway executa migrations em ordem de versão (V1, V2, V3...)
-- Uma vez executada, nunca é reexecutada (flyway_schema_history controla isso)

CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    full_name  VARCHAR(100) NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER',
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE INDEX idx_users_username ON users (username);
CREATE INDEX idx_users_email    ON users (email);
CREATE INDEX idx_users_active   ON users (active);

-- Seed: usuário admin padrão (senha: Admin@123)
-- BCrypt hash de 'Admin@123' com strength 12
INSERT INTO users (username, password, email, full_name, role)
VALUES (
    'admin',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewYpR1mJoI3h5SnS',
    'admin@taskflow.com',
    'Administrador',
    'ADMIN'
);
