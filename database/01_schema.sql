-- =====================================================================
-- Modo Guardián - Esquema de base de datos (MySQL 8 / MariaDB 10.6+)
-- Autor: Sebastián Covarrubias - DSY1105 Desarrollo de Aplicaciones Móviles
-- Cada microservicio tiene su propia base de datos (database-per-service).
-- =====================================================================

-- ---------------------------------------------------------------------
-- ms-usuarios
-- ---------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS modoguardian_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE modoguardian_usuarios;

CREATE TABLE IF NOT EXISTS usuarios (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(80)  NOT NULL,
    email               VARCHAR(120) NOT NULL UNIQUE,
    password_hash       VARCHAR(255) NOT NULL,
    telefono            VARCHAR(20),
    rol                 VARCHAR(20)  NOT NULL,
    activo              BIT(1)       NOT NULL DEFAULT 1,
    fecha_creacion      DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6),
    CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ADMIN','SUPERVISOR','OPERADOR','CLIENTE'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS codigos_recuperacion (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    email               VARCHAR(120) NOT NULL,
    codigo              VARCHAR(6)   NOT NULL,
    expira_en           DATETIME(6)  NOT NULL,
    usado               BIT(1)       NOT NULL DEFAULT 0,
    fecha_creacion      DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6),
    INDEX idx_codigo_email (email)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ms-operaciones
-- ---------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS modoguardian_operaciones CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE modoguardian_operaciones;

CREATE TABLE IF NOT EXISTS clientes (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(80)  NOT NULL,
    rut                 VARCHAR(12)  NOT NULL UNIQUE,
    email               VARCHAR(120) NOT NULL,
    telefono            VARCHAR(20),
    direccion           VARCHAR(200) NOT NULL,
    fecha_creacion      DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedidos (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id          BIGINT        NOT NULL,
    descripcion         VARCHAR(255)  NOT NULL,
    monto               DECIMAL(12,2) NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    creado_por          VARCHAR(120)  NOT NULL,
    fecha_creacion      DATETIME(6)   NOT NULL,
    fecha_actualizacion DATETIME(6),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT chk_pedido_estado CHECK (estado IN ('PENDIENTE','EN_RUTA','ENTREGADO','CANCELADO')),
    INDEX idx_pedido_estado (estado)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS entregas (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id           BIGINT       NOT NULL UNIQUE,
    operador_email      VARCHAR(120) NOT NULL,
    exitosa             BIT(1)       NOT NULL,
    latitud             DOUBLE,
    longitud            DOUBLE,
    foto_base64         LONGTEXT,
    observacion         VARCHAR(255),
    fecha_creacion      DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6),
    CONSTRAINT fk_entrega_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
) ENGINE=InnoDB;
