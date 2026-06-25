-- -------------------------------------------------------------
-- olimpiadas_db - Esquema de Base de Datos y Scripts de Migración
-- Base de datos: olimpiadas_db | Motor: PostgreSQL 15+
-- -------------------------------------------------------------

-- =============================================================
-- 1. ESTRUCTURA ORIGINAL (Soporte de instalación y retrocompatibilidad)
-- =============================================================

CREATE TABLE IF NOT EXISTS paises (
    codigo_iso      CHAR(3)         PRIMARY KEY,
    nombre          VARCHAR(100)    NOT NULL UNIQUE
);

-- Se crea la tabla atletas inicialmente con la columna historica 'delegacion'
CREATE TABLE IF NOT EXISTS atletas (
    id              SERIAL          PRIMARY KEY,
    nombres         VARCHAR(100)    NOT NULL CHECK (LENGTH(TRIM(nombres)) > 0),
    apellidos       VARCHAR(100)    NOT NULL CHECK (LENGTH(TRIM(apellidos)) > 0),
    disciplina      VARCHAR(60)     NOT NULL,
    categoria       VARCHAR(40)     NOT NULL,
    dni_pasaporte   VARCHAR(20)     NOT NULL UNIQUE,
    delegacion      VARCHAR(100),    -- Columna vieja de texto plano para datos legacy
    pais_codigo     CHAR(3),         -- Columna nueva que albergara la relacion FK
    activo          BOOLEAN         DEFAULT TRUE,
    fecha_registro  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- TABLA: medallero (historico estatico)
CREATE TABLE IF NOT EXISTS medallero (
    pais            VARCHAR(100)    PRIMARY KEY,
    oro             INT             NOT NULL DEFAULT 0 CHECK (oro >= 0),
    plata           INT             NOT NULL DEFAULT 0 CHECK (plata >= 0),
    bronce          INT             NOT NULL DEFAULT 0 CHECK (bronce >= 0)
);

-- =============================================================
-- 2. SIEMBRA DE DATOS INICIALES (Países oficiales y datos antiguos)
-- =============================================================

-- Catalogo oficial de comites olimpicos
INSERT INTO paises (codigo_iso, nombre) VALUES
('PER', 'Perú'),
('USA', 'Estados Unidos'),
('CHN', 'China'),
('JPN', 'Japón'),
('FRA', 'Francia'),
('GER', 'Alemania'),
('GBR', 'Reino Unido'),
('AUS', 'Australia'),
('BRA', 'Brasil'),
('ARG', 'Argentina'),
('MEX', 'México'),
('COL', 'Colombia'),
('ESP', 'España'),
('ITA', 'Italia'),
('CAN', 'Canadá'),
('ECU', 'Ecuador'),
('CHI', 'Chile'),
('VEN', 'Venezuela'),
('URU', 'Uruguay'),
('PAR', 'Paraguay'),
('BOL', 'Bolivia'),
('CUB', 'Cuba'),
('JAM', 'Jamaica'),
('KEN', 'Kenia'),
('ETH', 'Etiopía'),
('RSA', 'Sudáfrica'),
('EGY', 'Egipto'),
('MAR', 'Marruecos'),
('NED', 'Países Bajos'),
('BEL', 'Bélgica'),
('SUI', 'Suiza'),
('SWE', 'Suecia'),
('NOR', 'Noruega'),
('DEN', 'Dinamarca'),
('FIN', 'Finlandia'),
('POL', 'Polonia'),
('GRE', 'Grecia'),
('TUR', 'Turquía'),
('KOR', 'Corea del Sur'),
('IND', 'India'),
('NZL', 'Nueva Zelanda')
ON CONFLICT (codigo_iso) DO NOTHING;

-- Insercion de atletas con datos legacy (texto plano en delegacion)
INSERT INTO atletas (nombres, apellidos, disciplina, categoria, dni_pasaporte, delegacion, activo)
VALUES
    ('Juan Carlos',   'Pérez Quispe',   'atletismo', 'mayores',  '12345678', 'Perú', TRUE),
    ('María Elena',   'Torres Rojas',   'natacion',  'juvenil',  '87654321', 'Brasil', TRUE),
    ('Carlos Andrés', 'Mamani Flores',  'ciclismo',  'mayores',  'PE123456', 'Perú', TRUE)
ON CONFLICT (dni_pasaporte) DO NOTHING;

-- =============================================================
-- 3. SCRIPT DE MIGRACIÓN Y LIMPIEZA DE DATOS (Fase de Consolidación)
-- =============================================================

-- A. Homologacion de registros existentes (Mapeo de delegacion legacy a codigo ISO)
UPDATE atletas SET pais_codigo = 'PER' WHERE delegacion IN ('Perú', 'Peru');
UPDATE atletas SET pais_codigo = 'BRA' WHERE delegacion = 'Brasil';
UPDATE atletas SET pais_codigo = 'ARG' WHERE delegacion = 'Argentina';
UPDATE atletas SET pais_codigo = 'COL' WHERE delegacion = 'Colombia';
UPDATE atletas SET pais_codigo = 'CHI' WHERE delegacion = 'Chile';
UPDATE atletas SET pais_codigo = 'ECU' WHERE delegacion = 'Ecuador';

-- B. Saneamiento de valores nulos, huérfanos o incorrectos a default 'PER'
UPDATE atletas 
SET pais_codigo = 'PER' 
WHERE pais_codigo IS NULL 
   OR pais_codigo NOT IN (SELECT codigo_iso FROM paises);

-- C. Blindaje de integridad referencial DDL (Alteracion y constraints)
-- Ajusta el tipo de columna y la establece como obligatoria (NOT NULL)
ALTER TABLE atletas ALTER COLUMN pais_codigo TYPE CHAR(3);
ALTER TABLE atletas ALTER COLUMN pais_codigo SET NOT NULL;

-- Agrega la restriccion de clave foranea de manera segura
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_atletas_paises'
    ) THEN
        ALTER TABLE atletas 
        ADD CONSTRAINT fk_atletas_paises 
        FOREIGN KEY (pais_codigo) REFERENCES paises(codigo_iso);
    END IF;
END $$;

-- Elimina la columna legacy redundante una vez migrados los datos
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'atletas' AND column_name = 'delegacion'
    ) THEN
        ALTER TABLE atletas DROP COLUMN delegacion;
    END IF;
END $$;

-- Indices adicionales para optimizar consultas de busqueda
CREATE UNIQUE INDEX IF NOT EXISTS idx_atletas_dni_unique ON atletas (dni_pasaporte);
CREATE INDEX IF NOT EXISTS idx_atletas_disciplina ON atletas (disciplina);

-- =============================================================
-- 4. ESTRUCTURA DINÁMICA DE COMPETENCIAS
-- =============================================================

CREATE TABLE IF NOT EXISTS competencias (
    id                  SERIAL          PRIMARY KEY,
    disciplina          VARCHAR(60)     NOT NULL,
    evento              VARCHAR(100)    NOT NULL,
    fase                VARCHAR(50)     NOT NULL,
    fecha_hora          TIMESTAMP       NOT NULL,
    lugar               VARCHAR(150)    NOT NULL,
    estado              VARCHAR(20)     NOT NULL DEFAULT 'PROGRAMADO', -- PROGRAMADO, EN_VIVO, FINALIZADO
    atleta_oro_id       INT             REFERENCES atletas(id) ON DELETE SET NULL,
    atleta_plata_id     INT             REFERENCES atletas(id) ON DELETE SET NULL,
    atleta_bronce_id    INT             REFERENCES atletas(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_competencias_fecha_hora ON competencias (fecha_hora);

-- Poblamiento de competencias oficiales asociando IDs reales de atletas sembrados
TRUNCATE TABLE competencias RESTART IDENTITY CASCADE;

INSERT INTO competencias (disciplina, evento, fase, fecha_hora, lugar, estado, atleta_oro_id, atleta_plata_id, atleta_bronce_id)
VALUES
    ('atletismo', '100m Planos Masculino', 'Final', '2026-07-15 10:00:00', 'Estadio Nacional', 'FINALIZADO', 
     (SELECT id FROM atletas WHERE dni_pasaporte = '12345678'), 
     (SELECT id FROM atletas WHERE dni_pasaporte = 'PE123456'), 
     (SELECT id FROM atletas WHERE dni_pasaporte = '87654321')),
     
    ('natacion', '100m Libre Femenino', 'Clasificatorias', '2026-07-15 11:30:00', 'Centro Acuático Videna', 'EN_VIVO', 
     NULL, NULL, NULL),
     
    ('voley', 'Vóley Sala: Perú vs Brasil', 'Fase de Grupos', '2026-07-15 14:00:00', 'Polideportivo del Callao', 'PROGRAMADO', 
     NULL, NULL, NULL),
     
    ('ciclismo', 'Ciclismo de Ruta Contrarreloj', 'Final', '2026-07-15 15:30:00', 'Circuito Costa Verde', 'PROGRAMADO', 
     NULL, NULL, NULL),
     
    ('judo', 'Judo Masculino 73kg', 'Final', '2026-07-15 17:00:00', 'CAR Videna', 'FINALIZADO', 
     (SELECT id FROM atletas WHERE dni_pasaporte = 'PE123456'), 
     (SELECT id FROM atletas WHERE dni_pasaporte = '12345678'), 
     NULL);

-- =============================================================
-- 5. AGREGACIÓN DE MEDALLERO EN TIEMPO REAL
-- =============================================================

-- Vista dinamica para calcular el ranking olimpiado oficial
CREATE OR REPLACE VIEW vista_medallero AS
SELECT 
    p.codigo_iso,
    p.nombre AS pais,
    COALESCE(oro.cantidad, 0) AS oro,
    COALESCE(plata.cantidad, 0) AS plata,
    COALESCE(bronce.cantidad, 0) AS bronce,
    (COALESCE(oro.cantidad, 0) + COALESCE(plata.cantidad, 0) + COALESCE(bronce.cantidad, 0)) AS total
FROM paises p
LEFT JOIN (
    SELECT a.pais_codigo, COUNT(*) AS cantidad 
    FROM competencias c 
    INNER JOIN atletas a ON c.atleta_oro_id = a.id 
    WHERE c.estado = 'FINALIZADO' 
    GROUP BY a.pais_codigo
) oro ON p.codigo_iso = oro.pais_codigo
LEFT JOIN (
    SELECT a.pais_codigo, COUNT(*) AS cantidad 
    FROM competencias c 
    INNER JOIN atletas a ON c.atleta_plata_id = a.id 
    WHERE c.estado = 'FINALIZADO' 
    GROUP BY a.pais_codigo
) plata ON p.codigo_iso = plata.pais_codigo
LEFT JOIN (
    SELECT a.pais_codigo, COUNT(*) AS cantidad 
    FROM competencias c 
    INNER JOIN atletas a ON c.atleta_bronce_id = a.id 
    WHERE c.estado = 'FINALIZADO' 
    GROUP BY a.pais_codigo
) bronce ON p.codigo_iso = bronce.pais_codigo
ORDER BY oro DESC, plata DESC, bronce DESC, pais ASC;

-- Documentacion del esquema mediante comentarios
COMMENT ON TABLE paises IS 'Catálogo maestro internacional de países con código ISO de 3 letras.';
COMMENT ON TABLE atletas IS 'Registro oficial de atletas inscritos para Lima 2026.';
COMMENT ON TABLE competencias IS 'Control de eventos deportivos, cronogramas y podio olímpico.';
COMMENT ON VIEW vista_medallero IS 'Vista olimpica para computar el medallero olimpico dinamicamente (COI).';

-- Soporte de heráldica para países
ALTER TABLE paises ADD COLUMN IF NOT EXISTS url_bandera VARCHAR(255);
UPDATE paises SET url_bandera = LOWER(codigo_iso) || '.png' WHERE url_bandera IS NULL;
