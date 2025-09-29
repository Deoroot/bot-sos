SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRAN;

-- Paso final de confirmación
INSERT INTO dbo.bot_step(menu_id, codigo, prompt, input_tipo, requerido, orden)
SELECT m.id, N'CONFIRMADO', N'✅ Emergencia registrada. Gracias.', N'TEXT', 0, 50
FROM dbo.bot_menu m
WHERE m.codigo = N'SOS'
  AND NOT EXISTS (
        SELECT 1 FROM dbo.bot_step s
        WHERE s.menu_id = m.id AND s.codigo = N'CONFIRMADO'
      );

-- Transición por defecto: EVIDENCIA -> CONFIRMADO
INSERT INTO dbo.bot_transition(from_step_id, option_id, to_step_codigo)
SELECT s.id, NULL, N'CONFIRMADO'
FROM dbo.bot_step s
JOIN dbo.bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS'
  AND s.codigo = N'EVIDENCIA'
  AND NOT EXISTS (
        SELECT 1
        FROM dbo.bot_transition t
        WHERE t.from_step_id = s.id
          AND t.option_id IS NULL
          AND t.to_step_codigo = N'CONFIRMADO'
      );

-- (Opcional) Mapear lat/lng si luego decides capturarlos
-- INSERT INTO dbo.bot_field_map(step_id, nombre_campo, destino_tabla, destino_columna)
-- SELECT s.id, N'lat', N'reporte', N'lat'
-- FROM dbo.bot_step s JOIN dbo.bot_menu m ON m.id = s.menu_id
-- WHERE m.codigo = N'SOS' AND s.codigo = N'UBICACION'
--   AND NOT EXISTS (SELECT 1 FROM dbo.bot_field_map f WHERE f.step_id = s.id AND f.nombre_campo = N'lat');

-- INSERT INTO dbo.bot_field_map(step_id, nombre_campo, destino_tabla, destino_columna)
-- SELECT s.id, N'lng', N'reporte', N'lng'
-- FROM dbo.bot_step s JOIN dbo.bot_menu m ON m.id = s.menu_id
-- WHERE m.codigo = N'SOS' AND s.codigo = N'UBICACION'
--   AND NOT EXISTS (SELECT 1 FROM dbo.bot_field_map f WHERE f.step_id = s.id AND f.nombre_campo = N'lng');

-- Índices útiles (crear solo si no existen)
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = N'IX_bot_step_menu' AND object_id = OBJECT_ID(N'dbo.bot_step')
)
    CREATE INDEX IX_bot_step_menu ON dbo.bot_step(menu_id, codigo);

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = N'IX_bot_option_step_orden' AND object_id = OBJECT_ID(N'dbo.bot_option')
)
    CREATE INDEX IX_bot_option_step_orden ON dbo.bot_option(step_id, orden);

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = N'IX_bot_transition_from' AND object_id = OBJECT_ID(N'dbo.bot_transition')
)
    CREATE INDEX IX_bot_transition_from ON dbo.bot_transition(from_step_id);

COMMIT;