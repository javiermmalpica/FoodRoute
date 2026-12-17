-- FoodRoute - Script de instalación de base de datos
-- Proyecto Intermodular DAW
-- Sprint 2: Perfiles, roles y autorización de permisos

CREATE DATABASE IF NOT EXISTS foodroute
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE foodroute;

-- =====================================================
-- TABLA DE USUARIOS
-- =====================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    ciudad VARCHAR(100) NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO',
    password_hash VARCHAR(255) NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_usuario_rol
        CHECK (rol IN ('USUARIO', 'ESTABLECIMIENTO'))
);

-- =====================================================
-- TABLA DE RESTAURANTES
-- =====================================================

CREATE TABLE IF NOT EXISTS restaurantes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    descripcion TEXT,
    direccion VARCHAR(200),
    propietario_id BIGINT NULL,

    CONSTRAINT fk_restaurante_propietario
        FOREIGN KEY (propietario_id) REFERENCES usuarios(id)
);

-- =====================================================
-- TABLA DE RESEÑAS
-- =====================================================

CREATE TABLE IF NOT EXISTS resenas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    restaurante_id BIGINT NOT NULL,
    puntuacion INT NOT NULL,
    comentario TEXT,
    fecha_publicacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_resena_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios(id),

    CONSTRAINT fk_resena_restaurante
        FOREIGN KEY (restaurante_id) REFERENCES restaurantes(id),

    CONSTRAINT chk_resena_puntuacion
        CHECK (puntuacion BETWEEN 1 AND 5)
);

-- =====================================================
-- RESTAURANTES DE EJEMPLO
-- =====================================================

-- Los restaurantes iniciales no tienen propietario asignado.
-- Se evita insertarlos de nuevo si ya existen.

INSERT INTO restaurantes (nombre, ciudad, categoria)
SELECT 'La Pizza de Sevilla', 'Sevilla', 'Pizzería'
WHERE NOT EXISTS (
    SELECT 1 FROM restaurantes
    WHERE nombre = 'La Pizza de Sevilla'
      AND ciudad = 'Sevilla'
);

INSERT INTO restaurantes (nombre, ciudad, categoria)
SELECT 'El Rincón del Tapeo', 'Huelva', 'Tapas'
WHERE NOT EXISTS (
    SELECT 1 FROM restaurantes
    WHERE nombre = 'El Rincón del Tapeo'
      AND ciudad = 'Huelva'
);

INSERT INTO restaurantes (nombre, ciudad, categoria)
SELECT 'Burger House', 'Sevilla', 'Hamburguesería'
WHERE NOT EXISTS (
    SELECT 1 FROM restaurantes
    WHERE nombre = 'Burger House'
      AND ciudad = 'Sevilla'
);