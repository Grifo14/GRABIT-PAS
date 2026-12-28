-- ============================================================================
-- GRAB!T - MySQL Database Schema & Initial Seed Data
-- Based on the normalized PAD schema (Portuguese table/column names),
-- upgraded for Laravel Web API, Firebase Auth, Android App, and Backoffice.
-- ============================================================================

-- Create the database if it does not exist yet
CREATE DATABASE IF NOT EXISTS `grabit`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `grabit`;

-- Temporarily disable foreign key checks so we can re-import cleanly
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `pedido_detalhe`;
DROP TABLE IF EXISTS `pedido`;
DROP TABLE IF EXISTS `promocao`;
DROP TABLE IF EXISTS `produto`;
DROP TABLE IF EXISTS `cliente`;
DROP TABLE IF EXISTS `empresa`;
DROP TABLE IF EXISTS `estafeta`;
DROP TABLE IF EXISTS `localidade`;
DROP TABLE IF EXISTS `login`;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. Login table (central authentication for Clients, Restaurants, Couriers, Admins)
-- ============================================================================
CREATE TABLE `login` (
    `Cod_Login` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Firebase_UID` VARCHAR(128) NULL UNIQUE, -- Links account to Firebase Auth (Step 3)
    `Username` VARCHAR(150) NOT NULL UNIQUE, -- User email address
    `PassUser` VARCHAR(255) NOT NULL,        -- Bcrypt password hash (Laravel compatible)
    `FLG_User` ENUM('Cl', 'Emp', 'Est', 'Admin') NOT NULL, -- User role flag
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. Localidade table (normalized addresses for Clients and Restaurants)
-- ============================================================================
CREATE TABLE `localidade` (
    `Cod_Localidade` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Distrito` VARCHAR(100) NOT NULL,
    `Concelho` VARCHAR(100) NOT NULL,
    `Rua` VARCHAR(150) NOT NULL,
    `Cod_Postal` VARCHAR(20) NOT NULL,
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Localidade`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. Cliente table (customer profile & virtual wallet)
-- ============================================================================
CREATE TABLE `cliente` (
    `Cod_Cliente` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Nome` VARCHAR(100) NOT NULL,
    `Saldo` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `Cod_Localidade` INT UNSIGNED NOT NULL,
    `Cod_Login` INT UNSIGNED NOT NULL UNIQUE,
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Cliente`),
    CONSTRAINT `fk_cliente_localidade`
        FOREIGN KEY (`Cod_Localidade`) REFERENCES `localidade` (`Cod_Localidade`)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_cliente_login`
        FOREIGN KEY (`Cod_Login`) REFERENCES `login` (`Cod_Login`)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. Empresa table (restaurants)
-- ============================================================================
CREATE TABLE `empresa` (
    `Cod_Empresa` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Nome` VARCHAR(100) NOT NULL,
    `Saldo` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `Rating` DECIMAL(2, 1) NOT NULL DEFAULT 4.5,
    `Ativo` TINYINT(1) NOT NULL DEFAULT 1, -- Allows admin to enable/disable restaurant
    `Cod_Localidade` INT UNSIGNED NOT NULL,
    `Cod_Login` INT UNSIGNED NOT NULL UNIQUE,
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Empresa`),
    CONSTRAINT `fk_empresa_localidade`
        FOREIGN KEY (`Cod_Localidade`) REFERENCES `localidade` (`Cod_Localidade`)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_empresa_login`
        FOREIGN KEY (`Cod_Login`) REFERENCES `login` (`Cod_Login`)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. Estafeta table (delivery couriers)
-- ============================================================================
CREATE TABLE `estafeta` (
    `Cod_Estafeta` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Nome` VARCHAR(100) NOT NULL,
    `Saldo` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `Veiculo` VARCHAR(100) NOT NULL,
    `Telefone` VARCHAR(30) NOT NULL DEFAULT '', -- Used by Android Delivery profile
    `Ativo` TINYINT(1) NOT NULL DEFAULT 1,
    `Cod_Login` INT UNSIGNED NOT NULL UNIQUE,
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Estafeta`),
    CONSTRAINT `fk_estafeta_login`
        FOREIGN KEY (`Cod_Login`) REFERENCES `login` (`Cod_Login`)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 6. Produto table (restaurant menu items)
-- ============================================================================
CREATE TABLE `produto` (
    `Cod_Produto` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Nome` VARCHAR(100) NOT NULL,
    `Descricao` TEXT NULL, -- Product description shown in Android menu
    `Stock` INT NOT NULL DEFAULT 0,
    `Preco_Unitario` DECIMAL(10, 2) NOT NULL,
    `Ativo` TINYINT(1) NOT NULL DEFAULT 1,
    `Cod_Empresa` INT UNSIGNED NOT NULL,
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Produto`),
    CONSTRAINT `fk_produto_empresa`
        FOREIGN KEY (`Cod_Empresa`) REFERENCES `empresa` (`Cod_Empresa`)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 7. Pedido table (orders)
-- Status flow:
--   Pendente -> A Preparar -> A Aguardar Estafeta -> Em Caminho -> Entregue (or Cancelado)
-- ============================================================================
CREATE TABLE `pedido` (
    `Cod_Pedido` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Data_Hora` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `Valor_Total` DECIMAL(10, 2) NOT NULL,
    `Estado` ENUM(
        'Pendente',
        'A Preparar',
        'A Aguardar Estafeta',
        'Em Caminho',
        'Entregue',
        'Cancelado'
    ) NOT NULL DEFAULT 'Pendente',
    `Cod_Cliente` INT UNSIGNED NOT NULL,
    `Cod_Empresa` INT UNSIGNED NOT NULL,
    `Cod_Estafeta` INT UNSIGNED NULL, -- NULL until a courier accepts the delivery
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Pedido`),
    CONSTRAINT `fk_pedido_cliente`
        FOREIGN KEY (`Cod_Cliente`) REFERENCES `cliente` (`Cod_Cliente`)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_pedido_empresa`
        FOREIGN KEY (`Cod_Empresa`) REFERENCES `empresa` (`Cod_Empresa`)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_pedido_estafeta`
        FOREIGN KEY (`Cod_Estafeta`) REFERENCES `estafeta` (`Cod_Estafeta`)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 8. Pedido Detalhe table (order items)
-- ============================================================================
CREATE TABLE `pedido_detalhe` (
    `Cod_Detalhe` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Cod_Pedido` INT UNSIGNED NOT NULL,
    `Cod_Produto` INT UNSIGNED NULL, -- Nullable so order history stays intact if product is deleted
    `Nome_Produto` VARCHAR(100) NOT NULL, -- Snapshot of product name at order time
    `Quantidade` INT NOT NULL,
    `Preco_Na_Hora` DECIMAL(10, 2) NOT NULL, -- Snapshot of unit price at order time
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Detalhe`),
    CONSTRAINT `fk_detalhe_pedido`
        FOREIGN KEY (`Cod_Pedido`) REFERENCES `pedido` (`Cod_Pedido`)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_detalhe_produto`
        FOREIGN KEY (`Cod_Produto`) REFERENCES `produto` (`Cod_Produto`)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 9. Promocao table (dynamic promotions for Android PromoScreen & Backoffice)
-- ============================================================================
CREATE TABLE `promocao` (
    `Cod_Promocao` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Cod_Empresa` INT UNSIGNED NOT NULL,
    `Titulo` VARCHAR(150) NOT NULL,
    `Desconto_Percentagem` INT NOT NULL DEFAULT 0,
    `Ativa` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`Cod_Promocao`),
    CONSTRAINT `fk_promocao_empresa`
        FOREIGN KEY (`Cod_Empresa`) REFERENCES `empresa` (`Cod_Empresa`)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Initial Seed Data
-- Bcrypt password hashes (Laravel compatible):
--   All test accounts (Cl / Emp / Est): "123"
--   Admin backoffice account (Admin):   "admin123"
-- ============================================================================

-- Logins
INSERT INTO `login` (`Cod_Login`, `Username`, `PassUser`, `FLG_User`) VALUES
(1, 'mcd@grabt.com',      '$2y$12$Dci5.hXZslX8WF1wXyBNUOHl9GK0gxlsb2BaF8PwcI6gjzI.0mUmm', 'Emp'),
(2, 'kfc@grabt.com',      '$2y$12$Dci5.hXZslX8WF1wXyBNUOHl9GK0gxlsb2BaF8PwcI6gjzI.0mUmm', 'Emp'),
(3, 'bk@grabt.com',       '$2y$12$Dci5.hXZslX8WF1wXyBNUOHl9GK0gxlsb2BaF8PwcI6gjzI.0mUmm', 'Emp'),
(4, 'ph@grabt.com',       '$2y$12$Dci5.hXZslX8WF1wXyBNUOHl9GK0gxlsb2BaF8PwcI6gjzI.0mUmm', 'Emp'),
(5, 'cliente@grabt.com',  '$2y$12$Dci5.hXZslX8WF1wXyBNUOHl9GK0gxlsb2BaF8PwcI6gjzI.0mUmm', 'Cl'),
(6, 'estafeta@grabt.com', '$2y$12$Dci5.hXZslX8WF1wXyBNUOHl9GK0gxlsb2BaF8PwcI6gjzI.0mUmm', 'Est'),
(7, 'admin@grabt.com',    '$2y$12$evRihSZcMwVRVb3aRP8xHOYbRHm3ee32cmtKUZI2BPPu4KXi6LHgC', 'Admin');

-- Localidades
INSERT INTO `localidade` (`Cod_Localidade`, `Distrito`, `Concelho`, `Rua`, `Cod_Postal`) VALUES
(1, 'Lisboa', 'Lisboa', 'Rua Direita',          '1000-001'),
(2, 'Lisboa', 'Lisboa', 'Rua Esquerda',         '2000-001'),
(3, 'Porto',  'Porto',  'Avenida Central',      '3000-001'),
(4, 'Faro',   'Faro',   'Praça Nova',           '4000-001'),
(5, 'Beja',   'Beja',   'Avenida 5 de Outubro', '7800-001');

-- Empresas (Restaurantes)
INSERT INTO `empresa` (`Cod_Empresa`, `Nome`, `Saldo`, `Rating`, `Ativo`, `Cod_Localidade`, `Cod_Login`) VALUES
(1, 'McDonald''s',  0.00, 4.6, 1, 1, 1),
(2, 'KFC',          0.00, 4.4, 1, 2, 2),
(3, 'Burger King',  0.00, 4.5, 1, 3, 3),
(4, 'Pizza Hut',    0.00, 4.7, 1, 4, 4);

-- Clientes
INSERT INTO `cliente` (`Cod_Cliente`, `Nome`, `Saldo`, `Cod_Localidade`, `Cod_Login`) VALUES
(1, 'Gustavo Santos', 50.00, 5, 5);

-- Estafetas
INSERT INTO `estafeta` (`Cod_Estafeta`, `Nome`, `Saldo`, `Veiculo`, `Telefone`, `Ativo`, `Cod_Login`) VALUES
(1, 'Lucas Oliveira', 0.00, 'Mota 125cc', '912345678', 1, 6);

-- Produtos
INSERT INTO `produto` (`Nome`, `Descricao`, `Stock`, `Preco_Unitario`, `Ativo`, `Cod_Empresa`) VALUES
('Menu Big Mac',    'O clássico com dois hambúrgueres, molho especial, batatas e bebida.', 10,  7.50, 1, 1),
('McChicken',       'Frango panado estaladiço com alface e maionese.',                     15,  5.20, 1, 1),
('Batatas Fritas',  'As mais famosas do mundo.',                                           50,  2.80, 1, 1),
('Balde de Frango', 'Receita secreta crocante para partilhar.',                             8, 14.90, 1, 2),
('Menu Whopper',    'Hambúrguer grelhado na chama com batatas e bebida.',                  12,  8.20, 1, 3),
('Pizza Pepperoni', 'Massa pan com queijo mozzarella e pepperoni.',                        10, 12.50, 1, 4);

-- Promocoes
INSERT INTO `promocao` (`Cod_Empresa`, `Titulo`, `Desconto_Percentagem`, `Ativa`) VALUES
(1, '-30% EM TODOS OS MENUS', 30, 1),
(2, 'BALDE 2x1',              50, 1),
(4, 'TAXA DE ENTREGA GRÁTIS',  0, 1);
