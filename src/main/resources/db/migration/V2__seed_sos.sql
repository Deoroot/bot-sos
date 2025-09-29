SET NOCOUNT ON;

-- Menú
INSERT INTO bot_menu (codigo, titulo, descripcion)
VALUES (N'SOS', N'SOS ciudadano', N'Flujo base SOS');

-- TIPO
INSERT INTO bot_step (menu_id, codigo, prompt, input_tipo, requerido, orden)
SELECT m.id, N'TIPO', N'¿Cuál es el tipo de emergencia?', N'BUTTON', 1, 10
FROM bot_menu m
WHERE m.codigo = N'SOS';

-- DATOS
INSERT INTO bot_step (menu_id, codigo, prompt, input_tipo, requerido, orden)
SELECT m.id, N'DATOS', N'Bríndame tu nombre completo.', N'TEXT', 1, 20
FROM bot_menu m
WHERE m.codigo = N'SOS';

-- UBICACION
INSERT INTO bot_step (menu_id, codigo, prompt, input_tipo, requerido, orden)
SELECT m.id, N'UBICACION', N'Envía distrito + dirección o comparte tu ubicación.', N'TEXT', 1, 30
FROM bot_menu m
WHERE m.codigo = N'SOS';

-- EVIDENCIA
INSERT INTO bot_step (menu_id, codigo, prompt, input_tipo, requerido, orden)
SELECT m.id, N'EVIDENCIA',
       N'Puedes enviar hasta 2 evidencias (foto/video/audio). Escribe "ok" para omitir.',
       N'TEXT', 0, 40
FROM bot_menu m
WHERE m.codigo = N'SOS';

-- Opciones del paso TIPO
INSERT INTO bot_option (step_id, codigo, etiqueta, payload_valor, orden)
SELECT s.id, N'1', N'POLICIAL',     N'POLICIAL',     1
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'TIPO';

INSERT INTO bot_option (step_id, codigo, etiqueta, payload_valor, orden)
SELECT s.id, N'2', N'HOSPITALARIO', N'HOSPITALARIO', 2
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'TIPO';

INSERT INTO bot_option (step_id, codigo, etiqueta, payload_valor, orden)
SELECT s.id, N'3', N'INCENDIO',     N'INCENDIO',     3
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'TIPO';

-- Transiciones
-- TIPO -> (según opción) -> DATOS
INSERT INTO bot_transition (from_step_id, option_id, to_step_codigo)
SELECT s.id, o.id, N'DATOS'
FROM bot_step s
JOIN bot_menu m  ON m.id = s.menu_id
JOIN bot_option o ON o.step_id = s.id
WHERE m.codigo = N'SOS' AND s.codigo = N'TIPO';

-- DATOS -> UBICACION (por defecto)
INSERT INTO bot_transition (from_step_id, option_id, to_step_codigo)
SELECT s.id, NULL, N'UBICACION'
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'DATOS';

-- UBICACION -> EVIDENCIA (por defecto)
INSERT INTO bot_transition (from_step_id, option_id, to_step_codigo)
SELECT s.id, NULL, N'EVIDENCIA'
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'UBICACION';

-- Mapeos
-- TIPO (reporte.tipo)
INSERT INTO bot_field_map (step_id, nombre_campo, destino_tabla, destino_columna)
SELECT s.id, N'tipo', N'reporte', N'tipo'
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'TIPO';

-- DATOS (reportante.nombre_completo)
INSERT INTO bot_field_map (step_id, nombre_campo, destino_tabla, destino_columna)
SELECT s.id, N'nombreReportante', N'reportante', N'nombre_completo'
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'DATOS';

-- UBICACION (reporte.direccion)
INSERT INTO bot_field_map (step_id, nombre_campo, destino_tabla, destino_columna)
SELECT s.id, N'direccion', N'reporte', N'direccion'
FROM bot_step s
JOIN bot_menu m ON m.id = s.menu_id
WHERE m.codigo = N'SOS' AND s.codigo = N'UBICACION';