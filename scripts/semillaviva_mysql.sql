-- SemillaViva (MySQL 8). Borra y vuelve a crear la base de datos.
DROP DATABASE IF EXISTS semillaviva;
CREATE DATABASE semillaviva CHARACTER SET utf8mb4;
USE semillaviva;

CREATE TABLE custodio (
    rut              VARCHAR(12) PRIMARY KEY,
    nombre_completo  VARCHAR(80) NOT NULL,
    comuna           VARCHAR(50) NOT NULL,
    contacto         VARCHAR(80) NOT NULL
);

CREATE TABLE muestra (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(6)  NOT NULL UNIQUE,
    tipo           VARCHAR(10) NOT NULL CHECK (tipo IN ('Semilla','Esqueje')),
    nombre_comun   VARCHAR(60) NOT NULL,
    especie        VARCHAR(80) NOT NULL,
    cantidad       INT NOT NULL CHECK (cantidad > 0),
    temporada      VARCHAR(10) NOT NULL,
    rareza         VARCHAR(12) NOT NULL,
    rut_custodio   VARCHAR(12) NOT NULL,
    estado         VARCHAR(10) NOT NULL CHECK (estado IN ('CATALOGADA','RESERVADA','ENTREGADA','DEVUELTA','CERRADA')),
    fecha_registro DATE NOT NULL,
    germinacion      INT CHECK (germinacion BETWEEN 1 AND 100),
    estratificacion  BOOLEAN,
    largo_cm         INT CHECK (largo_cm BETWEEN 3 AND 60),
    sustrato         VARCHAR(10),
    FOREIGN KEY (rut_custodio) REFERENCES custodio(rut)
);

-- Datos iniciales (ficticios)
INSERT INTO custodio VALUES ('11111111-1', 'Ana Rojas', 'Maipú', 'ana@ejemplo.cl');
INSERT INTO custodio VALUES ('22222222-2', 'Luis Soto', 'Ñuñoa', 'luis@ejemplo.cl');
