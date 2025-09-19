INSERT INTO bot_menu(codigo, titulo, descripcion) VALUES ('SOS','SOS ciudadano','Flujo base SOS');

-- TIPO
INSERT INTO bot_step(menu_id,codigo,prompt,input_tipo,requerido,orden)
SELECT id,'TIPO','¿Cuál es el tipo de emergencia?','BUTTON',TRUE,10 FROM bot_menu WHERE codigo='SOS';

-- DATOS
INSERT INTO bot_step(menu_id,codigo,prompt,input_tipo,requerido,orden)
SELECT id,'DATOS','Bríndame tu nombre completo.','TEXT',TRUE,20 FROM bot_menu WHERE codigo='SOS';

-- UBICACION
INSERT INTO bot_step(menu_id,codigo,prompt,input_tipo,requerido,orden)
SELECT id,'UBICACION','Envía distrito + dirección o comparte tu ubicación.','TEXT',TRUE,30 FROM bot_menu WHERE codigo='SOS';

-- EVIDENCIA
INSERT INTO bot_step(menu_id,codigo,prompt,input_tipo,requerido,orden)
SELECT id,'EVIDENCIA','Puedes enviar hasta 2 evidencias (foto/video/audio). Escribe "ok" para omitir.','TEXT',FALSE,40 FROM bot_menu WHERE codigo='SOS';

-- Opciones del paso TIPO
INSERT INTO bot_option(step_id,codigo,etiqueta,payload_valor,orden)
SELECT s.id,'1','POLICIAL','POLICIAL',1 FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id WHERE m.codigo='SOS' AND s.codigo='TIPO';
INSERT INTO bot_option(step_id,codigo,etiqueta,payload_valor,orden)
SELECT s.id,'2','HOSPITALARIO','HOSPITALARIO',2 FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id WHERE m.codigo='SOS' AND s.codigo='TIPO';
INSERT INTO bot_option(step_id,codigo,etiqueta,payload_valor,orden)
SELECT s.id,'3','INCENDIO','INCENDIO',3 FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id WHERE m.codigo='SOS' AND s.codigo='TIPO';

-- Transiciones
-- TIPO -> (según opción) -> DATOS
INSERT INTO bot_transition(from_step_id,option_id,to_step_codigo)
SELECT s.id,o.id,'DATOS'
FROM bot_step s
JOIN bot_menu m ON m.id=s.menu_id
JOIN bot_option o ON o.step_id=s.id
WHERE m.codigo='SOS' AND s.codigo='TIPO';

-- DATOS -> UBICACION (por defecto)
INSERT INTO bot_transition(from_step_id, option_id, to_step_codigo)
SELECT s.id, NULL,'UBICACION'
FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
WHERE m.codigo='SOS' AND s.codigo='DATOS';

-- UBICACION -> EVIDENCIA (por defecto)
INSERT INTO bot_transition(from_step_id, option_id, to_step_codigo)
SELECT s.id, NULL,'EVIDENCIA'
FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
WHERE m.codigo='SOS' AND s.codigo='UBICACION';

-- Mapeos
-- TIPO (se guarda en reporte.tipo)
INSERT INTO bot_field_map(step_id,nombre_campo,destino_tabla,destino_columna)
SELECT s.id,'tipo','reporte','tipo'
FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
WHERE m.codigo='SOS' AND s.codigo='TIPO';

-- DATOS (reportante.nombre_completo)
INSERT INTO bot_field_map(step_id,nombre_campo,destino_tabla,destino_columna)
SELECT s.id,'nombreReportante','reportante','nombre_completo'
FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
WHERE m.codigo='SOS' AND s.codigo='DATOS';

-- UBICACION (reporte.direccion; podrías añadir lat/lng luego)
INSERT INTO bot_field_map(step_id,nombre_campo,destino_tabla,destino_columna)
SELECT s.id,'direccion','reporte','direccion'
FROM bot_step s JOIN bot_menu m ON m.id=s.menu_id
WHERE m.codigo='SOS' AND s.codigo='UBICACION';