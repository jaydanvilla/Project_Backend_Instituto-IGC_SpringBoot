-- ============================================================================
-- V1: Creación inicial del esquema del Instituto IGC
--
-- Este script refleja el modelo de entidades actual (catálogos, usuarios,
-- instructores, cursos y solicitudes de contacto). En una base nueva Flyway lo
-- ejecuta completo. En la base local existente, baseline-on-migrate=true y
-- baseline-version=1 hacen que Flyway marque la base como versión 1 y omita
-- este archivo, evitando conflictos con las tablas ya creadas.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Catálogos
-- ----------------------------------------------------------------------------
CREATE TABLE tipos_curso (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(50) NOT NULL,
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
);

CREATE TABLE modalidades (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(50) NOT NULL,
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
);

CREATE TABLE dias_semana (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(20) NOT NULL,
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
);

CREATE TABLE ubicaciones (
    id                 BIGSERIAL PRIMARY KEY,
    nombre             VARCHAR(150) NOT NULL,
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
);

CREATE TABLE horarios_entrada_salida (
    id                 BIGSERIAL PRIMARY KEY,
    hora               TIME(6) NOT NULL,
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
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
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
);

-- ----------------------------------------------------------------------------
-- Instructores (dependen de modalidades)
-- ----------------------------------------------------------------------------
CREATE TABLE instructores (
    id                 BIGSERIAL PRIMARY KEY,
    nombres            VARCHAR(150) NOT NULL,
    foto_url           TEXT,
    modalidad_id       BIGINT NOT NULL,
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6),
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
    fecha_creacion     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6),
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
    fecha_registro     TIMESTAMP(6),
    fecha_actualizacion TIMESTAMP(6)
);
