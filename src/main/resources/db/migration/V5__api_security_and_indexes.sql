SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRAN;

-- Tabla: api_client
IF OBJECT_ID(N'dbo.api_client', N'U') IS NULL
BEGIN
  CREATE TABLE dbo.api_client (
    id          BIGINT IDENTITY(1,1) NOT NULL
      CONSTRAINT PK_api_client PRIMARY KEY CLUSTERED,
    name        NVARCHAR(120) NOT NULL,
    api_key     NVARCHAR(160) NOT NULL UNIQUE,
    hmac_secret NVARCHAR(256) NOT NULL,
    allow_ips   NVARCHAR(1000) NULL,               -- CSV o CIDR; NULL = cualquiera
    is_active   BIT NOT NULL CONSTRAINT DF_api_client_active DEFAULT (1),
    created_at  DATETIMEOFFSET(0) NOT NULL 
                  CONSTRAINT DF_api_client_created DEFAULT (SYSUTCDATETIME())
  );
END;

-- Tabla: api_access_log
IF OBJECT_ID(N'dbo.api_access_log', N'U') IS NULL
BEGIN
  CREATE TABLE dbo.api_access_log (
    id         BIGINT IDENTITY(1,1) NOT NULL
      CONSTRAINT PK_api_access_log PRIMARY KEY CLUSTERED,
    client_id  BIGINT NULL,
    ts         DATETIMEOFFSET(0) NOT NULL 
                  CONSTRAINT DF_api_access_log_ts DEFAULT (SYSUTCDATETIME()),
    method     NVARCHAR(10) NULL,
    path       NVARCHAR(500) NULL,
    query      NVARCHAR(1000) NULL,
    status     INT NULL,
    latency_ms INT NULL,
    remote_ip  NVARCHAR(100) NULL,
    CONSTRAINT FK_api_access_log_client
      FOREIGN KEY (client_id) REFERENCES dbo.api_client(id)
  );
END;

-- Índice para paginado en reporte (created_at, id)
IF NOT EXISTS (
  SELECT 1 FROM sys.indexes 
  WHERE name = N'IX_reporte_created_id' AND object_id = OBJECT_ID(N'dbo.reporte')
)
  CREATE INDEX IX_reporte_created_id ON dbo.reporte(created_at, id);

-- Evitar duplicados de evidencias por reporte
IF NOT EXISTS (
  SELECT 1 FROM sys.indexes 
  WHERE name = N'UX_evidencia_file' AND object_id = OBJECT_ID(N'dbo.evidencia')
)
  CREATE UNIQUE INDEX UX_evidencia_file ON dbo.evidencia(reporte_id, url_archivo);

-- Cliente de prueba (solo si no existe)
IF NOT EXISTS (
  SELECT 1 FROM dbo.api_client WHERE api_key = N'BOT_SOS_APIKEY_DEV_123'
)
  INSERT INTO dbo.api_client(name, api_key, hmac_secret, allow_ips)
  VALUES (N'connector-dev', N'BOT_SOS_APIKEY_DEV_123', N'BOT_SOS_HMAC_SECRET_DEV_456', NULL);

COMMIT;