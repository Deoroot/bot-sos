-- Agrega hash y tamaño al archivo de evidencia (ajustado para Hibernate)

-- Si no existe la columna sha256, la creamos como NVARCHAR(255)
IF COL_LENGTH('dbo.evidencia', 'sha256') IS NULL
    ALTER TABLE dbo.evidencia ADD sha256 NVARCHAR(255) NULL;
ELSE
BEGIN
    -- Si ya existe pero no coincide con lo que espera Hibernate, la ajustamos
    DECLARE @data_type NVARCHAR(128);
    SELECT @data_type = DATA_TYPE
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = 'dbo' AND TABLE_NAME = 'evidencia' AND COLUMN_NAME = 'sha256';

    IF @data_type <> 'nvarchar'
        ALTER TABLE dbo.evidencia ALTER COLUMN sha256 NVARCHAR(255) NULL;
END;

-- Si no existe la columna size_bytes, la agregamos
IF COL_LENGTH('dbo.evidencia', 'size_bytes') IS NULL
    ALTER TABLE dbo.evidencia ADD size_bytes BIGINT NULL;