-- Script DDL y DML compatible con PostgreSQL y YugabyteDB

-- 1. Tabla Proveedor
CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor SERIAL PRIMARY KEY,
    nombre_empresa VARCHAR(100) NOT NULL,
    contacto_nombre VARCHAR(100),
    telefono VARCHAR(15),
    email VARCHAR(100)
);

-- 2. Tabla Producto
CREATE TABLE IF NOT EXISTS producto (
    id_producto SERIAL PRIMARY KEY,
    codigo_barras VARCHAR(30) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio_venta_sugerido DECIMAL(10,2) NOT NULL CHECK (precio_venta_sugerido > 0),
    stock_actual INT NOT NULL DEFAULT 0 CHECK (stock_actual >= 0),
    stock_minimo INT NOT NULL DEFAULT 5 CHECK (stock_minimo >= 1)
);

-- 3. Tabla Incidencia_Proveedor
CREATE TABLE IF NOT EXISTS incidencia_proveedor (
    id_incidencia SERIAL PRIMARY KEY,
    id_proveedor INT NOT NULL,
    fecha_reporte TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_fallo VARCHAR(50) NOT NULL,
    descripcion TEXT,
    severidad VARCHAR(20) CHECK (severidad IN ('Baja', 'Media', 'Alta')),
    FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- 4. Tabla Compra (Encabezado)
CREATE TABLE IF NOT EXISTS compra (
    id_compra SERIAL PRIMARY KEY,
    id_proveedor INT NOT NULL,
    fecha_compra TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_compra DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total_compra >= 0),
    FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 5. Tabla Detalle_Compra
CREATE TABLE IF NOT EXISTS detalle_compra (
    id_detalle_compra SERIAL PRIMARY KEY,
    id_compra INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad_recibida INT NOT NULL CHECK (cantidad_recibida > 0),
    precio_compra_unitario DECIMAL(10,2) NOT NULL CHECK (precio_compra_unitario > 0),
    subtotal DECIMAL(10,2) NOT NULL CHECK (subtotal >= 0),
    FOREIGN KEY (id_compra) REFERENCES compra(id_compra)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 6. Tabla Turno
CREATE TABLE IF NOT EXISTS turno (
    id_turno SERIAL PRIMARY KEY,
    nombre_turno VARCHAR(20) NOT NULL UNIQUE CHECK (nombre_turno IN ('Matutino', 'Vespertino')),
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL
);

-- 7. Tabla Caja_Sesion
CREATE TABLE IF NOT EXISTS caja_sesion (
    id_sesion SERIAL PRIMARY KEY,
    id_turno INT NOT NULL,
    fecha DATE NOT NULL,
    monto_inicial DECIMAL(10,2) NOT NULL CHECK (monto_inicial >= 0),
    monto_final DECIMAL(10,2) DEFAULT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Abierta' CHECK (estado IN ('Abierta', 'Cerrada')),
    FOREIGN KEY (id_turno) REFERENCES turno(id_turno)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 8. Tabla Venta
CREATE TABLE IF NOT EXISTS venta (
    id_venta SERIAL PRIMARY KEY,
    id_sesion INT NOT NULL,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total >= 0),
    FOREIGN KEY (id_sesion) REFERENCES caja_sesion(id_sesion)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 9. Tabla Detalle_Venta
CREATE TABLE IF NOT EXISTS detalle_venta (
    id_detalle_venta SERIAL PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    costo_compra_unitario DECIMAL(10,2) NOT NULL CHECK (costo_compra_unitario > 0),
    precio_venta_unitario DECIMAL(10,2) NOT NULL CHECK (precio_venta_unitario > 0),
    subtotal DECIMAL(10,2) NOT NULL CHECK (subtotal >= 0),
    FOREIGN KEY (id_venta) REFERENCES venta(id_venta)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 10. Tabla Empleado (usuarios del sistema)
CREATE TABLE IF NOT EXISTS empleado (
    id_empleado SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('GERENTE', 'DEPENDIENTE')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 11. Tabla Bitacora (auditoría de acciones)
CREATE TABLE IF NOT EXISTS bitacora (
    id_bitacora SERIAL PRIMARY KEY,
    id_empleado INT,
    email_empleado VARCHAR(100),
    accion VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    metodo VARCHAR(10),
    ruta VARCHAR(255),
    estado INT,
    ip VARCHAR(45),
    exito BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_bitacora_fecha ON bitacora(fecha_hora DESC);
CREATE INDEX IF NOT EXISTS idx_bitacora_email ON bitacora(email_empleado);

-- Datos iniciales de prueba (DML)
INSERT INTO proveedor (nombre_empresa, contacto_nombre, telefono, email) VALUES
('Comercializadora Mae', 'Carlos Ruiz', '5551234567', 'cruiz@mae.com.mx'),
('Distribuidora BIC Mexico', 'Ana Gutierrez', '5559876543', 'ventas@bic.com.mx'),
('Grupo Papelero Scribe', 'Roberto Gomez', '5554567890', 'rgomez@scribe.com.mx')
ON CONFLICT DO NOTHING;

INSERT INTO producto (codigo_barras, nombre, precio_venta_sugerido, stock_actual, stock_minimo) VALUES
('750123450001', 'Cuaderno Profesional Raya 100 Hoja', 32.00, 45, 10),
('750123450002', 'Boligrafo Azul Punto Mediano', 7.50, 4, 15),
('750123450003', 'Tijeras Escolares Punta Roma', 22.50, 18, 5)
ON CONFLICT DO NOTHING;

INSERT INTO incidencia_proveedor (id_proveedor, tipo_fallo, descripcion, severidad) VALUES
(2, 'Faltante', 'Faltaron 2 cajas de boligrafos en el pedido #4521', 'Media'),
(3, 'Producto Defectuoso', 'Lote de cuadernos con espiral deformado', 'Alta'),
(1, 'Demora', 'Retraso de 3 dias sobre la fecha pactada de entrega', 'Baja')
ON CONFLICT DO NOTHING;

INSERT INTO compra (id_proveedor, fecha_compra, total_compra) VALUES
(3, '2026-09-01 10:00:00', 1850.00),
(2, '2026-09-02 11:30:00', 320.00),
(1, '2026-09-05 09:15:00', 600.00)
ON CONFLICT DO NOTHING;

INSERT INTO detalle_compra (id_compra, id_producto, cantidad_recibida, precio_compra_unitario, subtotal) VALUES
(1, 1, 100, 18.50, 1850.00),
(2, 2, 100, 3.20, 320.00),
(3, 3, 50, 12.00, 600.00)
ON CONFLICT DO NOTHING;

INSERT INTO turno (nombre_turno, hora_inicio, hora_fin) VALUES
('Matutino', '07:00:00', '15:00:00'),
('Vespertino', '15:00:00', '22:00:00')
ON CONFLICT DO NOTHING;

INSERT INTO caja_sesion (id_turno, fecha, monto_inicial, monto_final, estado) VALUES
(1, '2026-09-12', 500.00, 1420.00, 'Cerrada'),
(2, '2026-09-12', 500.00, 1180.00, 'Cerrada'),
(1, '2026-09-13', 500.00, NULL, 'Abierta')
ON CONFLICT DO NOTHING;

INSERT INTO venta (id_sesion, fecha_hora, total) VALUES
(1, '2026-09-12 09:15:00', 71.50),
(1, '2026-09-12 11:30:00', 64.00),
(3, '2026-09-13 08:45:00', 37.50)
ON CONFLICT DO NOTHING;

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, costo_compra_unitario, precio_venta_unitario, subtotal) VALUES
(1, 1, 2, 18.50, 32.00, 64.00),
(1, 2, 1, 3.20, 7.50, 7.50),
(2, 1, 2, 18.50, 32.00, 64.00),
(3, 3, 1, 12.00, 22.50, 22.50),
(3, 2, 2, 3.20, 7.50, 15.00)
ON CONFLICT DO NOTHING;
