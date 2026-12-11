
CREATE DATABASE IF NOT EXISTS gimnasio_energy
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gimnasio_energy;

DROP TABLE IF EXISTS servicio_gimnasio;
DROP TABLE IF EXISTS socio;

-- Tabla entidad relacionada (1 a N con servicio_gimnasio)
CREATE TABLE socio (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    correo          VARCHAR(120) NOT NULL,
    CONSTRAINT pk_socio PRIMARY KEY (rut),
    CONSTRAINT chk_socio_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- Tabla principal de servicios contratados
CREATE TABLE servicio_gimnasio (
    codigo_inscripcion   CHAR(7)      NOT NULL,
    rut_socio            VARCHAR(12)  NOT NULL,
    tipo_servicio        VARCHAR(30)  NOT NULL,
    duracion_meses       INT          NOT NULL,
    jornada_acceso       VARCHAR(10)  NOT NULL,
    evaluacion_fisica    TINYINT(1)   NOT NULL DEFAULT 0,
    estado               VARCHAR(15)  NOT NULL DEFAULT 'Inscrito',
    costo_total          INT          NOT NULL,

    -- Atributos propios de SalaMaquinas
    dias_semana          INT          NULL,
    nivel_acceso         VARCHAR(15)  NULL,

    -- Atributos propios de ClaseGrupal
    sesiones_mensuales   INT          NULL,
    disciplina           VARCHAR(30)  NULL,

    -- Atributos propios de EntrenamientoPersonal
    horas_semanales      INT          NULL,
    objetivo             VARCHAR(40)  NULL,

    CONSTRAINT pk_servicio PRIMARY KEY (codigo_inscripcion),
    CONSTRAINT fk_servicio_socio
        FOREIGN KEY (rut_socio) REFERENCES socio(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_codigo_formato CHECK (codigo_inscripcion REGEXP '^GE-[0-9]{4}$'),
    CONSTRAINT chk_duracion_rango CHECK (duracion_meses BETWEEN 1 AND 12),
    CONSTRAINT chk_jornada_val CHECK (jornada_acceso IN ('Mañana', 'Tarde', 'Full')),
    CONSTRAINT chk_estado_val CHECK (estado IN ('Inscrito', 'Activo', 'Finalizado')),
    CONSTRAINT chk_tipo_val CHECK (tipo_servicio IN ('SALA_MAQUINAS', 'CLASE_GRUPAL', 'ENTRENAMIENTO_PERSONAL'))
) ENGINE=InnoDB;

-- Datos iniciales de prueba (ficticios - C8)
INSERT INTO socio (rut, nombre_completo, telefono, correo) VALUES
('18456123-4', 'Camila Andrea Soto Rojas', '987654321', 'camila.soto@correo.cl'),
('17234890-K', 'Diego Ignacio Morales Vera', '976543210', 'diego.morales@correo.cl');

INSERT INTO servicio_gimnasio (
    codigo_inscripcion, rut_socio, tipo_servicio, duracion_meses,
    jornada_acceso, evaluacion_fisica, estado, costo_total,
    dias_semana, nivel_acceso, sesiones_mensuales, disciplina,
    horas_semanales, objetivo
) VALUES
('GE-0101', '18456123-4', 'SALA_MAQUINAS', 3, 'Full', 1, 'Activo', 166000, 4, 'VIP', NULL, NULL, NULL, NULL),
('GE-0102', '17234890-K', 'CLASE_GRUPAL', 6, 'Tarde', 0, 'Inscrito', 336000, NULL, NULL, 12, 'CrossFit', NULL, NULL);
