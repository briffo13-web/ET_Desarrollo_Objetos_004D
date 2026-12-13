CREATE DATABASE IF NOT EXISTS gymfuerza_db;
USE gymfuerza_db;

DROP TABLE IF EXISTS plan_entrenamiento;
DROP TABLE IF EXISTS socio;

CREATE TABLE socio (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    PRIMARY KEY (rut)
);

CREATE TABLE plan_entrenamiento (
    codigo VARCHAR(7) NOT NULL,
    tipo_plan VARCHAR(15) NOT NULL,
    nombre_plan VARCHAR(80) NOT NULL,
    duracion_meses INT NOT NULL,
    sesiones_semana INT NOT NULL,
    estado VARCHAR(15) NOT NULL,
    rut_socio VARCHAR(12) NOT NULL,
    nivel VARCHAR(15) NULL,
    ejercicios_sesion INT NULL,
    equipo VARCHAR(15) NULL,
    minutos_sesion INT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_plan_socio FOREIGN KEY (rut_socio) REFERENCES socio(rut)
);

-- RUT ficticios validos de prueba (C4) y datos 100% locales (C8)
INSERT INTO socio (rut, nombre_completo, telefono) VALUES
('16482913-8', 'Camila Rojas Soto', '912345678'),
('18734529-4', 'Diego Muñoz Silva', '987654321'),
('19548216-0', 'Valentina Soto Perez', '956781234');

INSERT INTO plan_entrenamiento (
    codigo, tipo_plan, nombre_plan, duracion_meses, sesiones_semana, estado,
    rut_socio, nivel, ejercicios_sesion, equipo, minutos_sesion
) VALUES
('MUS-001', 'MUSCULACION', 'Hipertrofia Base', 3, 4, 'En curso', '16482913-8', 'Intermedio', 8, NULL, NULL),
('CAR-001', 'CARDIO', 'Resistencia Aerobica', 2, 4, 'Inscrito', '16482913-8', NULL, NULL, 'Cinta', 50),
('MUS-002', 'MUSCULACION', 'Fuerza Total', 6, 5, 'Finalizado', '18734529-4', 'Avanzado', 10, NULL, NULL);
