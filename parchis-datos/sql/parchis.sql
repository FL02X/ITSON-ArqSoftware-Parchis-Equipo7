-- Base de datos local del Parchis en red: cada computadora guarda los perfiles
-- de quienes juegan en ella (estilo peer-to-peer, sin servidor central).
-- Ejecutar completo en MySQL Workbench (rayo). Borra la tabla del Hito 2B si existe.
CREATE DATABASE IF NOT EXISTS parchis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE parchis;

DROP TABLE IF EXISTS perfil;
CREATE TABLE perfil (
    nombre            VARCHAR(20) PRIMARY KEY,
    color_preferido   VARCHAR(10) NOT NULL,
    avatar            VARCHAR(40) NOT NULL,
    partidas_jugadas  INT NOT NULL DEFAULT 0,
    partidas_ganadas  INT NOT NULL DEFAULT 0
);
