-- ============================================================================
-- V1: Creación inicial del esquema del Instituto IGC
--
-- Este script refleja el modelo de entidades actual (catálogos, usuarios,
-- instructores, cursos y solicitudes de contacto) y siembra los datos
-- iniciales de los catálogos que alimentan los menús del frontend. En una base
-- nueva Flyway lo ejecuta completo. En la base local existente,
-- baseline-on-migrate=true y baseline-version=1 hacen que Flyway marque la base
-- como versión 1 y omita este archivo, evitando conflictos con las tablas ya
-- creadas.
--
-- Nota: el usuario administrador NO se crea aquí; se registra manualmente
-- después con un hash BCrypt generado desde Java.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Catálogos
-- ----------------------------------------------------------------------------
CREATE TABLE tipos_curso (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(50) NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE modalidades (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(50) NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dias_semana (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(20) NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ubicaciones (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(150) NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE horarios_entrada_salida (
    id                 BIGSERIAL PRIMARY KEY,
    hora               TIME(6) NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Usuarios de la aplicación (autenticación con Spring Security + JWT)
-- ----------------------------------------------------------------------------
CREATE TABLE usuarios (
    id                 BIGSERIAL PRIMARY KEY,
    username           VARCHAR(50) NOT NULL UNIQUE,
    password           VARCHAR(255) NOT NULL,
    rol                VARCHAR(20) NOT NULL,
    activo             BOOLEAN,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Instructores (dependen de modalidades)
-- ----------------------------------------------------------------------------
CREATE TABLE instructores (
    id                 BIGSERIAL PRIMARY KEY,
    nombres            VARCHAR(150) NOT NULL,
    foto_url           TEXT,
    modalidad_id       BIGINT NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_instructor_modalidad
        FOREIGN KEY (modalidad_id) REFERENCES modalidades (id)
);

-- ----------------------------------------------------------------------------
-- Cursos (dependen de catálogos e instructores)
-- ----------------------------------------------------------------------------
CREATE TABLE cursos (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(150) NOT NULL,
    descripcion        TEXT,
    imagen_detalle_url TEXT,
    tipo_curso_id      BIGINT NOT NULL,
    dia_id             BIGINT NOT NULL,
    ubicacion_id       BIGINT NOT NULL,
    hora_inicio_id     BIGINT NOT NULL,
    hora_fin_id        BIGINT NOT NULL,
    instructor_id      BIGINT NOT NULL,
    fecha_creacion     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_curso_tipo_curso
        FOREIGN KEY (tipo_curso_id) REFERENCES tipos_curso (id),
    CONSTRAINT fk_curso_dia
        FOREIGN KEY (dia_id) REFERENCES dias_semana (id),
    CONSTRAINT fk_curso_ubicacion
        FOREIGN KEY (ubicacion_id) REFERENCES ubicaciones (id),
    CONSTRAINT fk_curso_hora_inicio
        FOREIGN KEY (hora_inicio_id) REFERENCES horarios_entrada_salida (id),
    CONSTRAINT fk_curso_hora_fin
        FOREIGN KEY (hora_fin_id) REFERENCES horarios_entrada_salida (id),
    CONSTRAINT fk_curso_instructor
        FOREIGN KEY (instructor_id) REFERENCES instructores (id)
);

-- ----------------------------------------------------------------------------
-- Solicitudes de contacto enviadas desde el sitio web
-- ----------------------------------------------------------------------------
CREATE TABLE solicitudes_contacto (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(100) NOT NULL,
    correo             VARCHAR(150) NOT NULL,
    mensaje            TEXT,
    estado             VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    fecha_registro     TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Datos iniciales de catálogos (menús desplegables del frontend)
-- ----------------------------------------------------------------------------
INSERT INTO tipos_curso (nombre) VALUES ('Fundamental'), ('Complementario'), ('Nuevo');
INSERT INTO dias_semana (nombre) VALUES ('Martes'), ('Miércoles'), ('Jueves'), ('Viernes'), ('Sábado');
INSERT INTO modalidades (nombre) VALUES ('Presencial'), ('Híbrida'), ('Via Zoom');
INSERT INTO ubicaciones (nombre) VALUES ('Campus Guayaquil Central'), ('Estaca Durán Norte'), ('Estaca Samborondón');

-- Llenado automático de horarios cada 30 minutos (07:00 a 21:00)
INSERT INTO horarios_entrada_salida (hora) VALUES
('07:00:00'), ('07:30:00'), ('08:00:00'), ('08:30:00'), ('09:00:00'), ('09:30:00'), ('10:00:00'), ('10:30:00'),
('11:00:00'), ('11:30:00'), ('12:00:00'), ('12:30:00'), ('13:00:00'), ('13:30:00'), ('14:00:00'), ('14:30:00'),
('15:00:00'), ('15:30:00'), ('16:00:00'), ('16:30:00'), ('17:00:00'), ('17:30:00'), ('18:00:00'), ('18:30:00'),
('19:00:00'), ('19:30:00'), ('20:00:00'), ('20:30:00'), ('21:00:00');
