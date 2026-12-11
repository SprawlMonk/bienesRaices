-- =========================
-- DATABASE
-- =========================
DROP DATABASE IF EXISTS modulo6;
CREATE DATABASE modulo6 CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE modulo6;

-- =========================
-- TABLE: usuario
-- =========================
CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,

    -- Basic validation
    CONSTRAINT chk_email_format CHECK (email LIKE '%@%.%')
);

-- =========================
-- TABLE: rol
-- =========================
CREATE TABLE rol (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- =========================
-- TABLE: usuario_rol
-- =========================
CREATE TABLE usuario_rol (
    id_usuario INT NOT NULL,
    id_rol INT NOT NULL,

    PRIMARY KEY (id_usuario, id_rol),

    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_rol) REFERENCES rol(id_rol) ON DELETE CASCADE
);

-- =========================
-- TABLE: propiedad
-- =========================
CREATE TABLE propiedad (
    id_propiedad INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL,
    titulo TEXT NOT NULL,
    descripcion TEXT,
    precio DECIMAL(12,2) NOT NULL,
    ubicacion TEXT NOT NULL,
    id_usuario INT,

    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE SET NULL,

    -- Business rules
    CONSTRAINT chk_precio_propiedad CHECK (precio > 0)
  );

-- =========================
-- TABLE: propiedad_detalle
-- =========================
CREATE TABLE propiedad_detalle (
    id_propiedad_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_propiedad INT,
    habitaciones INT NOT NULL,
    banos INT NOT NULL,
    area INT NOT NULL,
    construidos INT,

    FOREIGN KEY (id_propiedad) REFERENCES propiedad(id_propiedad) ON DELETE CASCADE,

    -- Validation
    CONSTRAINT chk_area CHECK (area > 0)

);

-- =========================
-- TABLE: transaccion
-- =========================
CREATE TABLE transaccion (
    id_transaccion INT AUTO_INCREMENT PRIMARY KEY,
    id_propiedad INT NOT NULL,
    id_comprador INT NOT NULL,
    id_vendedor INT,
    precio_final DECIMAL(12,2) NOT NULL,

    FOREIGN KEY (id_propiedad) REFERENCES propiedad(id_propiedad) ON DELETE CASCADE,
    FOREIGN KEY (id_comprador) REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_vendedor) REFERENCES usuario(id_usuario)
);

-- =========================
-- TABLE: busqueda
-- =========================
CREATE TABLE busqueda (
    id_busqueda INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    tipo_propiedad VARCHAR(50),
    precio_min DECIMAL(12,2),
    precio_max DECIMAL(12,2),
    ubicacion TEXT,

    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE
);

-- =========================
-- TABLE: refresh_token
-- =========================
CREATE TABLE refresh_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    id_usuario INT,
    username VARCHAR(100) NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE
);

-- =========================
-- INITIAL DATA
-- =========================
INSERT INTO rol (nombre) VALUES 
('comprador'),
('vendedor'),
('admin');



