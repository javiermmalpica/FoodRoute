-- FoodRoute - Script de instalación de base de datos
-- Proyecto Intermodular DAW
-- Sprint 2: Incorporación del módulo de perfiles

CREATE DATABASE IF NOT EXISTS foodroute
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE foodroute;

-- Tabla de restaurantes
CREATE TABLE IF NOT EXISTS restaurantes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    descripcion TEXT,
    direccion VARCHAR(200)
);

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    ciudad VARCHAR(100) NULL,
    password_hash VARCHAR(255) NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de reseñas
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

-- Restaurantes de ejemplo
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