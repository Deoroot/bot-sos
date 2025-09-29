-- Esquema (opcional)
-- CREATE SCHEMA dbo;
-- GO

--------------------------------------------------------
-- Tabla: bot_menu
--------------------------------------------------------
IF OBJECT_ID('dbo.bot_menu', 'U') IS NOT NULL DROP TABLE dbo.bot_menu;
GO
CREATE TABLE dbo.bot_menu (
  id            BIGINT IDENTITY(1,1) NOT NULL,
  codigo        NVARCHAR(50) NOT NULL,
  titulo        NVARCHAR(120) NOT NULL,
  descripcion   NVARCHAR(500) NULL,
  activo        BIT NOT NULL CONSTRAINT DF_bot_menu_activo DEFAULT (1),
  CONSTRAINT PK_bot_menu PRIMARY KEY CLUSTERED (id),
  CONSTRAINT UQ_bot_menu_codigo UNIQUE (codigo)
);
GO

--------------------------------------------------------
-- Tabla: bot_step
--------------------------------------------------------
IF OBJECT_ID('dbo.bot_step', 'U') IS NOT NULL DROP TABLE dbo.bot_step;
GO
CREATE TABLE dbo.bot_step (
  id            BIGINT IDENTITY(1,1) NOT NULL,
  menu_id       BIGINT NOT NULL,
  codigo        NVARCHAR(50) NOT NULL,
  prompt        NVARCHAR(500) NOT NULL,
  input_tipo    NVARCHAR(30) NOT NULL,
  requerido     BIT NOT NULL CONSTRAINT DF_bot_step_requerido DEFAULT (1),
  regex_valida  NVARCHAR(300) NULL,
  orden         INT NOT NULL,
  CONSTRAINT PK_bot_step PRIMARY KEY CLUSTERED (id),
  CONSTRAINT UQ_bot_step_menu_codigo UNIQUE (menu_id, codigo),
  CONSTRAINT FK_bot_step_menu FOREIGN KEY (menu_id) REFERENCES dbo.bot_menu(id)
);
GO
CREATE INDEX IX_bot_step_menu_orden ON dbo.bot_step(menu_id, orden);
GO

--------------------------------------------------------
-- Tabla: bot_option
--------------------------------------------------------
IF OBJECT_ID('dbo.bot_option', 'U') IS NOT NULL DROP TABLE dbo.bot_option;
GO
CREATE TABLE dbo.bot_option (
  id             BIGINT IDENTITY(1,1) NOT NULL,
  step_id        BIGINT NOT NULL,
  codigo         NVARCHAR(50) NOT NULL,
  etiqueta       NVARCHAR(120) NOT NULL,
  payload_valor  NVARCHAR(120) NULL,
  orden          INT NOT NULL,
  activo         BIT NOT NULL CONSTRAINT DF_bot_option_activo DEFAULT (1),
  CONSTRAINT PK_bot_option PRIMARY KEY CLUSTERED (id),
  CONSTRAINT UQ_bot_option_step_codigo UNIQUE (step_id, codigo),
  CONSTRAINT FK_bot_option_step FOREIGN KEY (step_id) REFERENCES dbo.bot_step(id)
);
GO
CREATE INDEX IX_bot_option_step_orden ON dbo.bot_option(step_id, orden);
GO

--------------------------------------------------------
-- Tabla: bot_transition
--------------------------------------------------------
IF OBJECT_ID('dbo.bot_transition', 'U') IS NOT NULL DROP TABLE dbo.bot_transition;
GO
CREATE TABLE dbo.bot_transition (
  id             BIGINT IDENTITY(1,1) NOT NULL,
  from_step_id   BIGINT NOT NULL,
  option_id      BIGINT NULL,
  to_step_codigo NVARCHAR(50) NOT NULL,
  CONSTRAINT PK_bot_transition PRIMARY KEY CLUSTERED (id),
  CONSTRAINT FK_bot_transition_from FOREIGN KEY (from_step_id) REFERENCES dbo.bot_step(id),
  CONSTRAINT FK_bot_transition_option FOREIGN KEY (option_id) REFERENCES dbo.bot_option(id)
);
GO
CREATE INDEX IX_bot_transition_from ON dbo.bot_transition(from_step_id);
CREATE INDEX IX_bot_transition_opt ON dbo.bot_transition(option_id);
GO

--------------------------------------------------------
-- Tabla: bot_field_map
--------------------------------------------------------
IF OBJECT_ID('dbo.bot_field_map', 'U') IS NOT NULL DROP TABLE dbo.bot_field_map;
GO
CREATE TABLE dbo.bot_field_map (
  id               BIGINT IDENTITY(1,1) NOT NULL,
  step_id          BIGINT NOT NULL,
  nombre_campo     NVARCHAR(80) NOT NULL,
  destino_tabla    NVARCHAR(80) NOT NULL,
  destino_columna  NVARCHAR(80) NOT NULL,
  CONSTRAINT PK_bot_field_map PRIMARY KEY CLUSTERED (id),
  CONSTRAINT FK_bot_field_map_step FOREIGN KEY (step_id) REFERENCES dbo.bot_step(id)
);
GO
CREATE INDEX IX_bot_field_map_step ON dbo.bot_field_map(step_id);
GO

--------------------------------------------------------
-- Tabla: reporte  (ajustada a la entidad Java)
--------------------------------------------------------
IF OBJECT_ID('dbo.reporte', 'U') IS NOT NULL DROP TABLE dbo.reporte;
GO
CREATE TABLE dbo.reporte (
  id           BIGINT IDENTITY(1,1) NOT NULL
                 CONSTRAINT PK_reporte PRIMARY KEY CLUSTERED,
  tipo         NVARCHAR(50) NULL,
  descripcion  NVARCHAR(1000) NULL,
  distrito     NVARCHAR(200) NULL,
  direccion    NVARCHAR(500) NULL,
  lat          FLOAT(53) NULL,  -- Double en Java -> FLOAT(53) en SQL Server
  lng          FLOAT(53) NULL,
  telefono     NVARCHAR(50) NULL,
  estado       NVARCHAR(50) NULL,
  created_at   DATETIMEOFFSET(0) NOT NULL 
                  CONSTRAINT DF_reporte_created DEFAULT (SYSUTCDATETIME()),
  updated_at   DATETIMEOFFSET(0) NOT NULL 
                  CONSTRAINT DF_reporte_updated DEFAULT (SYSUTCDATETIME())
);
GO
CREATE INDEX IX_reporte_estado ON dbo.reporte(estado);
CREATE INDEX IX_reporte_telefono ON dbo.reporte(telefono);
GO

--------------------------------------------------------
-- Tabla: reportante
--------------------------------------------------------
IF OBJECT_ID('dbo.reportante', 'U') IS NOT NULL DROP TABLE dbo.reportante;
GO
CREATE TABLE dbo.reportante (
  id              BIGINT IDENTITY(1,1) NOT NULL
                    CONSTRAINT PK_reportante PRIMARY KEY CLUSTERED,
  reporte_id      BIGINT NOT NULL,
  nombre_completo NVARCHAR(200) NOT NULL,
  CONSTRAINT FK_reportante_reporte FOREIGN KEY (reporte_id)
    REFERENCES dbo.reporte(id) ON DELETE CASCADE
);
GO
CREATE INDEX IX_reportante_reporte ON dbo.reportante(reporte_id);
GO

--------------------------------------------------------
-- Tabla: evidencia
--------------------------------------------------------
IF OBJECT_ID('dbo.evidencia', 'U') IS NOT NULL DROP TABLE dbo.evidencia;
GO
CREATE TABLE dbo.evidencia (
  id            BIGINT IDENTITY(1,1) NOT NULL
                  CONSTRAINT PK_evidencia PRIMARY KEY CLUSTERED,
  reporte_id    BIGINT NOT NULL,
  tipo          NVARCHAR(20) NULL,
  url_archivo   NVARCHAR(500) NOT NULL,
  content_type  NVARCHAR(120) NULL,
  fuente        NVARCHAR(50) NULL,
  sha256        NVARCHAR(255) NULL,   -- ajustado para JPA (evita conflicto con char/varchar)
  size_bytes    BIGINT NULL,
  CONSTRAINT FK_evidencia_reporte FOREIGN KEY (reporte_id)
    REFERENCES dbo.reporte(id) ON DELETE CASCADE
);
GO
CREATE INDEX IX_evidencia_reporte ON dbo.evidencia(reporte_id);
GO