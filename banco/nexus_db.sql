-- Nexus Setup Manager — Script de Banco
-- Execute APÓS subir a aplicação pela primeira vez
-- O Hibernate cria as tabelas automaticamente

CREATE DATABASE IF NOT EXISTS nexus_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nexus_db;

-- Credenciais criadas automaticamente pelo DataInitializer:
-- ADMIN:   admin@nexus.com  / admin123
-- VENDEDOR: user@nexus.com  / user1234
