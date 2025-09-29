SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRAN;

-- Tabla: reporte
IF OBJECT_ID(N'dbo.reporte', N'U') IS NULL
BEGIN
  CREATE TABLE dbo.reporte (
    id           BIGINT IDENTITY(1,1) NOT NULL
      CONSTRAINT PK_reporte PRIMARY KEY CLUSTERED,
    tipo         NVARCHAR(50) NULL,            -- POLICIAL | HOSPITALARIO | INCENDIO
    descripcion  NVARCHAR(1000) NULL,
    distrito     NVARCHAR(200) NULL,
    direccion    NVARCHAR(500) NULL,
    lat          DECIMAL(9,6) NULL,            -- o FLOAT(53) si prefieres
    lng          DECIMAL(9,6) NULL,
    telefono     NVARCHAR(50) NULL,
    estado       NVARCHAR(50) NULL,            -- BORRADOR | REGISTRADO | ...
    created_at   DATETIMEOFFSET(0) NOT NULL 
                  CONSTRAINT DF_reporte_created DEFAULT (SYSUTCDATETIME()),
    updated_at   DATETIMEOFFSET(0) NOT NULL 
                  CONSTRAINT DF_reporte_updated DEFAULT (SYSUTCDATETIME())
  );
END;

-- Trigger para actualizar updated_at automáticamente
IF OBJECT_ID(N'dbo.tr_reporte_set_updated_at', N'TR') IS NOT NULL
  DROP TRIGGER dbo.tr_reporte_set_updated_at;
GO
CREATE TRIGGER dbo.tr_reporte_set_updated_at
ON dbo.reporte
AFTER UPDATE
AS
BEGIN
  SET NOCOUNT ON;
  UPDATE r
    SET updated_at = SYSUTCDATETIME()
  FROM dbo.reporte r
  JOIN inserted i ON i.id = r.id;
END;
GO

-- Tabla: reportante
IF OBJECT_ID(N'dbo.reportante', N'U') IS NULL
BEGIN
  CREATE TABLE dbo.reportante (
    id               BIGINT IDENTITY(1,1) NOT NULL
      CONSTRAINT PK_reportante PRIMARY KEY CLUSTERED,
    reporte_id       BIGINT NOT NULL,
    nombre_completo  NVARCHAR(200) NOT NULL,
    CONSTRAINT FK_reportante_reporte
      FOREIGN KEY (reporte_id) REFERENCES dbo.reporte(id)
      ON DELETE CASCADE
  );
END;

-- Tabla: evidencia
IF OBJECT_ID(N'dbo.evidencia', N'U') IS NULL
BEGIN
  CREATE TABLE dbo.evidencia (
    id            BIGINT IDENTITY(1,1) NOT NULL
      CONSTRAINT PK_evidencia PRIMARY KEY CLUSTERED,
    reporte_id    BIGINT NOT NULL,
    tipo          NVARCHAR(20) NULL,          -- IMAGE | VIDEO | AUDIO | FILE
    url_archivo   NVARCHAR(500) NOT NULL,     -- ej. /uploads/reporte-1/2025...jpg
    content_type  NVARCHAR(120) NULL,
    fuente        NVARCHAR(50) NULL,          -- WHATSAPP | APP | SIMULADOR
    CONSTRAINT FK_evidencia_reporte
      FOREIGN KEY (reporte_id) REFERENCES dbo.reporte(id)
      ON DELETE CASCADE
  );
END;

-- Índices (crear solo si no existen)
IF NOT EXISTS (
  SELECT 1 FROM sys.indexes 
  WHERE name = N'IX_reporte_estado' AND object_id = OBJECT_ID(N'dbo.reporte')
)
  CREATE INDEX IX_reporte_estado ON dbo.reporte(estado);

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes 
  WHERE name = N'IX_reporte_telefono' AND object_id = OBJECT_ID(N'dbo.reporte')
)
  CREATE INDEX IX_reporte_telefono ON dbo.reporte(telefono);

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes 
  WHERE name = N'IX_reportante_reporte' AND object_id = OBJECT_ID(N'dbo.reportante')
)
  CREATE INDEX IX_reportante_reporte ON dbo.reportante(reporte_id);

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes 
  WHERE name = N'IX_evidencia_reporte' AND object_id = OBJECT_ID(N'dbo.evidencia')
)
  CREATE INDEX IX_evidencia_reporte ON dbo.evidencia(reporte_id);

COMMIT;