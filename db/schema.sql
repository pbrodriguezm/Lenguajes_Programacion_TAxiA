-- ============================================================================
--  TaxiIA — Esquema de base de datos
--  Motor: MySQL 8.0 · InnoDB · utf8mb4 · Tercera Forma Normal (3NF)
--  Curso: Lenguajes de Programacion — UTP
--  Autor: Patrick Rodriguez Marquez
-- ============================================================================

DROP DATABASE IF EXISTS taxiia;
CREATE DATABASE taxiia
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE taxiia;

-- ----------------------------------------------------------------------------
-- 1. usuario  (entidad base: autenticacion y datos comunes)
-- ----------------------------------------------------------------------------
CREATE TABLE usuario (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  email         VARCHAR(120) NOT NULL,
  password_hash CHAR(60)     NOT NULL,                 -- BCrypt (coste 10)
  nombre        VARCHAR(100) NOT NULL,
  telefono      VARCHAR(20)  NULL,
  rol           ENUM('PASAJERO','CONDUCTOR','ADMIN') NOT NULL,
  estado        ENUM('ACTIVO','SUSPENDIDO') NOT NULL DEFAULT 'ACTIVO',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_usuario_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 2. pasajero  (1:1 con usuario)
-- ----------------------------------------------------------------------------
CREATE TABLE pasajero (
  usuario_id        BIGINT        NOT NULL,
  metodo_pago_pref  ENUM('EFECTIVO','TARJETA','BILLETERA') NOT NULL DEFAULT 'EFECTIVO',
  calif_promedio    DECIMAL(2,1)  NOT NULL DEFAULT 5.0,
  PRIMARY KEY (usuario_id),
  CONSTRAINT fk_pasajero_usuario FOREIGN KEY (usuario_id)
    REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 3. conductor  (1:1 con usuario)
-- ----------------------------------------------------------------------------
CREATE TABLE conductor (
  usuario_id      BIGINT        NOT NULL,
  licencia        VARCHAR(20)   NOT NULL,
  estado_disp     ENUM('EN_LINEA','OCUPADO','DESCONECTADO') NOT NULL DEFAULT 'DESCONECTADO',
  calif_promedio  DECIMAL(2,1)  NOT NULL DEFAULT 5.0,
  PRIMARY KEY (usuario_id),
  UNIQUE KEY uq_conductor_licencia (licencia),
  CONSTRAINT fk_conductor_usuario FOREIGN KEY (usuario_id)
    REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 4. vehiculo  (N:1 con conductor)
-- ----------------------------------------------------------------------------
CREATE TABLE vehiculo (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  conductor_id  BIGINT       NOT NULL,
  placa         VARCHAR(10)  NOT NULL,
  marca         VARCHAR(40)  NOT NULL,
  modelo        VARCHAR(40)  NOT NULL,
  color         VARCHAR(30)  NOT NULL,
  anio          SMALLINT     NOT NULL,
  capacidad     TINYINT      NOT NULL DEFAULT 4,
  PRIMARY KEY (id),
  UNIQUE KEY uq_vehiculo_placa (placa),
  KEY idx_vehiculo_conductor (conductor_id),
  CONSTRAINT fk_vehiculo_conductor FOREIGN KEY (conductor_id)
    REFERENCES conductor (usuario_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 5. viaje  (nucleo operativo)
-- ----------------------------------------------------------------------------
CREATE TABLE viaje (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  pasajero_id    BIGINT        NOT NULL,
  conductor_id   BIGINT        NULL,                   -- NULL hasta el emparejamiento
  vehiculo_id    BIGINT        NULL,
  origen         VARCHAR(160)  NOT NULL,
  destino        VARCHAR(160)  NOT NULL,
  origen_lat     DECIMAL(9,6)  NULL,
  origen_lng     DECIMAL(9,6)  NULL,
  destino_lat    DECIMAL(9,6)  NULL,
  destino_lng    DECIMAL(9,6)  NULL,
  distancia_km   DECIMAL(6,2)  NULL,
  tarifa         DECIMAL(8,2)  NOT NULL,
  estado         ENUM('SOLICITADO','ASIGNADO','EN_CURSO','FINALIZADO','CANCELADO')
                 NOT NULL DEFAULT 'SOLICITADO',
  solicitado_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  finalizado_at  DATETIME      NULL,
  PRIMARY KEY (id),
  KEY idx_viaje_pasajero (pasajero_id),
  KEY idx_viaje_conductor (conductor_id),
  KEY idx_viaje_estado (estado),
  CONSTRAINT fk_viaje_pasajero  FOREIGN KEY (pasajero_id)  REFERENCES pasajero (usuario_id),
  CONSTRAINT fk_viaje_conductor FOREIGN KEY (conductor_id) REFERENCES conductor (usuario_id),
  CONSTRAINT fk_viaje_vehiculo  FOREIGN KEY (vehiculo_id)  REFERENCES vehiculo (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 6. pago  (1:1 con viaje)
-- ----------------------------------------------------------------------------
CREATE TABLE pago (
  id         BIGINT        NOT NULL AUTO_INCREMENT,
  viaje_id   BIGINT        NOT NULL,
  monto      DECIMAL(8,2)  NOT NULL,
  metodo     ENUM('EFECTIVO','TARJETA','BILLETERA') NOT NULL,
  estado     ENUM('PENDIENTE','PAGADO','REEMBOLSADO') NOT NULL DEFAULT 'PENDIENTE',
  pagado_at  DATETIME      NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_pago_viaje (viaje_id),
  CONSTRAINT fk_pago_viaje FOREIGN KEY (viaje_id)
    REFERENCES viaje (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 7. calificacion  (N:1 con viaje)
-- ----------------------------------------------------------------------------
CREATE TABLE calificacion (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  viaje_id    BIGINT   NOT NULL,
  autor_rol   ENUM('PASAJERO','CONDUCTOR') NOT NULL,
  puntaje     TINYINT  NOT NULL,                        -- 1..5
  comentario  VARCHAR(255) NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_calif_viaje (viaje_id),
  CONSTRAINT fk_calif_viaje FOREIGN KEY (viaje_id)
    REFERENCES viaje (id) ON DELETE CASCADE,
  CONSTRAINT ck_calif_puntaje CHECK (puntaje BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 8. anunciante  (modelo de negocio: financia la plataforma)
-- ----------------------------------------------------------------------------
CREATE TABLE anunciante (
  id        BIGINT       NOT NULL AUTO_INCREMENT,
  nombre    VARCHAR(100) NOT NULL,
  rubro     VARCHAR(60)  NOT NULL,
  contacto  VARCHAR(120) NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 9. anuncio  (N:1 con anunciante) — segmentado por franja horaria y zona
-- ----------------------------------------------------------------------------
CREATE TABLE anuncio (
  id              BIGINT        NOT NULL AUTO_INCREMENT,
  anunciante_id   BIGINT        NOT NULL,
  titulo          VARCHAR(120)  NOT NULL,
  contenido       VARCHAR(255)  NOT NULL,
  franja_inicio   TIME          NOT NULL,
  franja_fin      TIME          NOT NULL,
  zona            VARCHAR(60)    NULL,
  costo_impresion DECIMAL(6,2)  NOT NULL,              -- ingreso por impresion
  activo          BOOLEAN       NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  KEY idx_anuncio_anunciante (anunciante_id),
  KEY idx_anuncio_franja (franja_inicio, franja_fin),
  CONSTRAINT fk_anuncio_anunciante FOREIGN KEY (anunciante_id)
    REFERENCES anunciante (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 10. impresion_anuncio  (hecho: anuncio mostrado durante un viaje)
-- ----------------------------------------------------------------------------
CREATE TABLE impresion_anuncio (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  anuncio_id    BIGINT       NOT NULL,
  viaje_id      BIGINT       NOT NULL,
  conductor_id  BIGINT       NOT NULL,
  mostrado_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ingreso       DECIMAL(6,2) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_imp_anuncio (anuncio_id),
  KEY idx_imp_viaje (viaje_id),
  KEY idx_imp_conductor (conductor_id),
  CONSTRAINT fk_imp_anuncio   FOREIGN KEY (anuncio_id)   REFERENCES anuncio (id),
  CONSTRAINT fk_imp_viaje     FOREIGN KEY (viaje_id)     REFERENCES viaje (id),
  CONSTRAINT fk_imp_conductor FOREIGN KEY (conductor_id) REFERENCES conductor (usuario_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
--  DATOS DE EJEMPLO (seed)
-- ============================================================================
-- Password de todos: "taxiia123"  -> hash BCrypt de ejemplo
SET @h = '$2a$10$N9qo8uLOickgx2ZMRZoMy.MH/rNVMb0fQ6bQ0uI0xqk8mXcJ6lJ3G';

INSERT INTO usuario (email, password_hash, nombre, telefono, rol) VALUES
 ('patrick@taxiia.pe', @h, 'Patrick Rodriguez', '987654321', 'PASAJERO'),
 ('maria.q@taxiia.pe',  @h, 'Maria Quispe',     '981112223', 'PASAJERO'),
 ('carlos.m@taxiia.pe', @h, 'Carlos Mendoza',   '965443321', 'CONDUCTOR'),
 ('lucia.r@taxiia.pe',  @h, 'Lucia Rojas',      '954332211', 'CONDUCTOR'),
 ('admin@taxiia.pe',    @h, 'Administrador',    '900000000', 'ADMIN');

INSERT INTO pasajero (usuario_id, metodo_pago_pref) VALUES (1,'TARJETA'), (2,'EFECTIVO');
INSERT INTO conductor (usuario_id, licencia, estado_disp, calif_promedio) VALUES
 (3,'Q-1029384','EN_LINEA',4.9), (4,'Q-5566778','EN_LINEA',4.8);

INSERT INTO vehiculo (conductor_id, placa, marca, modelo, color, anio, capacidad) VALUES
 (3,'ABC-123','Toyota','Yaris','Gris',2021,4),
 (4,'XYZ-908','Kia','Rio','Blanco',2022,4);

INSERT INTO viaje (pasajero_id, conductor_id, vehiculo_id, origen, destino, distancia_km, tarifa, estado, finalizado_at) VALUES
 (1,3,1,'Av. Universitaria 1801, Lima','Jockey Plaza, Surco',6.80,14.50,'FINALIZADO',NOW()),
 (2,4,2,'San Juan de Lurigancho','Centro de Lima',9.20,18.50,'EN_CURSO',NULL);

INSERT INTO pago (viaje_id, monto, metodo, estado, pagado_at) VALUES
 (1,14.50,'TARJETA','PAGADO',NOW());

INSERT INTO calificacion (viaje_id, autor_rol, puntaje, comentario) VALUES
 (1,'PASAJERO',5,'Excelente servicio'), (1,'CONDUCTOR',5,'Pasajero puntual');

INSERT INTO anunciante (nombre, rubro, contacto) VALUES
 ('Cafe Altomayo','Bebidas','ventas@altomayo.pe'),
 ('Bembos','Comida rapida','mkt@bembos.pe');

INSERT INTO anuncio (anunciante_id, titulo, contenido, franja_inicio, franja_fin, zona, costo_impresion) VALUES
 (1,'Cafe Altomayo','2x1 en bebidas calientes','18:00:00','20:00:00','Surco',0.95),
 (2,'Bembos','Combo clasico a S/ 15.90','12:00:00','15:00:00','Lima',0.80);

INSERT INTO impresion_anuncio (anuncio_id, viaje_id, conductor_id, ingreso) VALUES
 (1,1,3,0.95), (1,2,4,0.95);

-- ============================================================================
--  CONSULTAS DE DEMOSTRACION (apoyan los modulos de IA / reportes)
-- ============================================================================
-- Ingresos por publicidad del dia
-- SELECT SUM(ingreso) AS ingreso_publicidad FROM impresion_anuncio WHERE DATE(mostrado_at)=CURDATE();

-- Demanda de viajes por hora (prediccion de demanda)
-- SELECT HOUR(solicitado_at) AS hora, COUNT(*) AS viajes
-- FROM viaje GROUP BY HOUR(solicitado_at) ORDER BY hora;

-- Conductores disponibles para emparejamiento
-- SELECT u.nombre, c.calif_promedio FROM conductor c
-- JOIN usuario u ON u.id=c.usuario_id WHERE c.estado_disp='EN_LINEA'
-- ORDER BY c.calif_promedio DESC;
