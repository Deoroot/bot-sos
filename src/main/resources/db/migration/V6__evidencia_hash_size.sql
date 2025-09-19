-- Agrega hash y tamaño al archivo de evidencia
ALTER TABLE evidencia ADD COLUMN sha256 VARCHAR(64);
ALTER TABLE evidencia ADD COLUMN size_bytes BIGINT;