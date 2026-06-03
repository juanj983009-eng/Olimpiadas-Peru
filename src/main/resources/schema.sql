-- -------------------------------------------------------------
-- olimpiadas_db - DDL de Referencia
-- Base de datos: olimpiadas_db | Motor: PostgreSQL 15+
-- -------------------------------------------------------------

-- TABLA: atletas
CREATE TABLE IF NOT EXISTS atletas (
    id              SERIAL          PRIMARY KEY,
    nombres         VARCHAR(100)    NOT NULL CHECK (LENGTH(TRIM(nombres)) > 0),
    apellidos       VARCHAR(100)    NOT NULL CHECK (LENGTH(TRIM(apellidos)) > 0),
    disciplina      VARCHAR(60)     NOT NULL,
    categoria       VARCHAR(40)     NOT NULL,
    dni_pasaporte   VARCHAR(20)     NOT NULL UNIQUE,
    delegacion      VARCHAR(100)    NOT NULL,
    activo          BOOLEAN         DEFAULT TRUE,
    fecha_registro  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Indices para optimizar busquedas frecuentes y reforzar unicidad
CREATE UNIQUE INDEX IF NOT EXISTS idx_atletas_dni_unique 
    ON atletas (dni_pasaporte);

CREATE INDEX IF NOT EXISTS idx_atletas_disciplina 
    ON atletas (disciplina);

-- TABLA: medallero
CREATE TABLE IF NOT EXISTS medallero (
    pais            VARCHAR(100)    PRIMARY KEY,
    oro             INT             NOT NULL DEFAULT 0 CHECK (oro >= 0),
    plata           INT             NOT NULL DEFAULT 0 CHECK (plata >= 0),
    bronce          INT             NOT NULL DEFAULT 0 CHECK (bronce >= 0)
);

-- Comentarios de documentacion
COMMENT ON TABLE atletas IS 'Registro oficial de atletas inscritos para Lima 2026.';
COMMENT ON TABLE medallero IS 'Tabla de medallero acumulado por delegacion.';

-- DATOS DE PRUEBA
INSERT INTO medallero (pais, oro, plata, bronce)
VALUES
    ('Perú', 12, 8, 10),
    ('Brasil', 25, 18, 20),
    ('Colombia', 18, 15, 12),
    ('Argentina', 10, 12, 14),
    ('Chile', 8, 10, 9),
    ('Ecuador', 6, 5, 8)
ON CONFLICT (pais) DO UPDATE 
SET oro = EXCLUDED.oro, plata = EXCLUDED.plata, bronce = EXCLUDED.bronce;

INSERT INTO atletas (nombres, apellidos, disciplina, categoria, dni_pasaporte, delegacion, activo)
VALUES
    ('Juan Carlos',   'Pérez Quispe',   'atletismo', 'mayores',  '12345678', 'Perú', TRUE),
    ('María Elena',   'Torres Rojas',   'natacion',  'juvenil',  '87654321', 'Brasil', TRUE),
    ('Carlos Andrés', 'Mamani Flores',  'ciclismo',  'mayores',  'PE123456', 'Perú', TRUE)
ON CONFLICT (dni_pasaporte) DO NOTHING;
