CREATE DATABASE IF NOT EXISTS patitas_sanas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE patitas_sanas;

CREATE TABLE IF NOT EXISTS tutor (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS mascota (
    codigo_ficha VARCHAR(15) PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    edad INT NOT NULL,
    peso DECIMAL(5,2) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    rut_tutor VARCHAR(12) NOT NULL,
    tamano VARCHAR(15) NULL,
    vacuna_antirrabica TINYINT(1) NULL,
    estilo_vida VARCHAR(15) NULL,
    esterilizado TINYINT(1) NULL,
    CONSTRAINT fk_mascota_tutor FOREIGN KEY (rut_tutor) REFERENCES tutor(rut)
);
