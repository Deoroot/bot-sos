/* V3__param_menu_dynamic.sql */

/* Paso final de confirmación */
INSERT INTO bot_step(menu_id,codigo,prompt,input_tipo,requerido,orden)
SELECT id,'CONFIRMADO','✅ Emergencia registrada. Gracias.','TEXT',FALSE,50
FROM bot_menu WHERE codigo='SOS';

/* Transición por defecto: EVIDENCIA -> CONFIRMADO */
INSERT INTO bot_transition(from_step_id, option_id, to_step_codigo)
SELECT s.id, NULL,'CONFIRMADO'
FROM bot_step s
JOIN bot_menu m ON m.id=s.menu_id
WHERE m.codigo='SOS' AND s.codigo='EVIDENCIA';

/* Campos adicionales (ejemplo de lat/lng si luego decides capturarlos) */
-- (Opcional) Mapear lat/lng como campos del paso UBICACION
-- INSERT INTO bot_field_map(step_id,nombre_campo,destino_tabla,destino_columna)
-- SELECT s.id,'lat','reporte','lat' FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
--  WHERE m.codigo='SOS' AND s.codigo='UBICACION';
-- INSERT INTO bot_field_map(step_id,nombre_campo,destino_tabla,destino_columna)
-- SELECT s.id,'lng','reporte','lng' FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
--  WHERE m.codigo='SOS' AND s.codigo='UBICACION';

/* Índices útiles */
CREATE INDEX IF NOT EXISTS ix_step_menu ON bot_step(menu_id, codigo);
CREATE INDEX IF NOT EXISTS ix_opt_step ON bot_option(step_id, orden);
CREATE INDEX IF NOT EXISTS ix_trans_from ON bot_transition(from_step_id);