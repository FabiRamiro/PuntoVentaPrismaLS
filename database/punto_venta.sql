-- Esquema limpio de PuntoVentaOCR para desarrollo y demostración.
-- Compatible con MySQL 8.0 o posterior.

CREATE DATABASE IF NOT EXISTS punto_venta
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE punto_venta;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS detalle_devoluciones;
DROP TABLE IF EXISTS devoluciones;
DROP TABLE IF EXISTS comprobantes_ocr;
DROP TABLE IF EXISTS detalle_ventas;
DROP TABLE IF EXISTS alertas_stock;
DROP TABLE IF EXISTS sesiones;
DROP TABLE IF EXISTS bitacora_acciones;
DROP TABLE IF EXISTS ventas;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS configuraciones;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS categorias;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS roles;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre_rol VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    estado BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    telefono VARCHAR(20),
    id_rol INT NOT NULL,
    estado ENUM('ACTIVO', 'INACTIVO', 'BLOQUEADO', 'SUSPENDIDO') DEFAULT 'ACTIVO',
    intentos_fallidos INT DEFAULT 0,
    bloqueado BOOLEAN DEFAULT FALSE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por INT,
    modificado_por INT,
    ultimo_acceso TIMESTAMP NULL,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
) ENGINE=InnoDB;

CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    categoria_padre INT,
    estado BOOLEAN DEFAULT TRUE,
    icono VARCHAR(50),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    creado_por INT,
    modificado_por INT,
    CONSTRAINT fk_categoria_padre FOREIGN KEY (categoria_padre)
        REFERENCES categorias(id_categoria) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    codigo_barras VARCHAR(50) UNIQUE,
    codigo_interno VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    descripcion_corta VARCHAR(255),
    descripcion_larga TEXT,
    id_categoria INT,
    marca VARCHAR(100),
    precio_compra DECIMAL(10, 2) NOT NULL,
    precio_venta DECIMAL(10, 2) NOT NULL,
    stock INT DEFAULT 0,
    stock_minimo INT DEFAULT 5,
    unidad_medida VARCHAR(20) DEFAULT 'PIEZA',
    imagen VARCHAR(255),
    estado ENUM('ACTIVO', 'INACTIVO', 'AGOTADO', 'DESCONTINUADO') DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por INT,
    modificado_por INT,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria)
        REFERENCES categorias(id_categoria) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100),
    rfc VARCHAR(13) UNIQUE,
    telefono VARCHAR(20),
    email VARCHAR(100),
    direccion TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    credito DECIMAL(10, 2) DEFAULT 0,
    estado BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE ventas (
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    numero_venta VARCHAR(20) NOT NULL UNIQUE,
    fecha DATETIME NOT NULL,
    id_usuario INT NOT NULL,
    id_cliente INT,
    subtotal DECIMAL(10, 2) NOT NULL,
    iva DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    metodo_pago ENUM('EFECTIVO', 'TARJETA', 'TRANSFERENCIA') NOT NULL,
    estado ENUM('COMPLETADA', 'PENDIENTE', 'ANULADA', 'EN_PROCESO') DEFAULT 'COMPLETADA',
    motivo_anulacion TEXT,
    CONSTRAINT fk_venta_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE detalle_ventas (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad DECIMAL(10, 2) NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    descuento DECIMAL(10, 2) DEFAULT 0,
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta)
        REFERENCES ventas(id_venta) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
) ENGINE=InnoDB;

CREATE TABLE comprobantes_ocr (
    id_comprobante INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT,
    imagen_original VARCHAR(255) NOT NULL,
    imagen_procesada VARCHAR(255),
    banco_emisor VARCHAR(100),
    cuenta_remitente VARCHAR(50),
    monto_detectado DECIMAL(10, 2),
    fecha_transferencia DATE,
    referencia_operacion VARCHAR(100) UNIQUE,
    nombre_beneficiario VARCHAR(200),
    estado_validacion ENUM('VALIDADO', 'PENDIENTE', 'RECHAZADO', 'ERROR_PROCESAMIENTO') DEFAULT 'PENDIENTE',
    datos_extraidos JSON,
    fecha_procesamiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_usuario_validador INT,
    observaciones TEXT,
    CONSTRAINT fk_comprobante_venta FOREIGN KEY (id_venta)
        REFERENCES ventas(id_venta) ON DELETE SET NULL,
    CONSTRAINT fk_comprobante_usuario FOREIGN KEY (id_usuario_validador)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE devoluciones (
    id_devolucion INT AUTO_INCREMENT PRIMARY KEY,
    numero_devolucion VARCHAR(20) NOT NULL UNIQUE,
    id_venta_original INT NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    monto_total DECIMAL(10, 2) NOT NULL,
    estado ENUM('PENDIENTE', 'APROBADA', 'RECHAZADA', 'PROCESADA') DEFAULT 'PENDIENTE',
    id_procesado_por INT NOT NULL,
    id_autorizado_por INT,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_procesamiento TIMESTAMP NULL,
    fecha_devolucion TIMESTAMP NULL,
    CONSTRAINT fk_devolucion_venta FOREIGN KEY (id_venta_original) REFERENCES ventas(id_venta),
    CONSTRAINT fk_devolucion_procesado FOREIGN KEY (id_procesado_por) REFERENCES usuarios(id_usuario),
    CONSTRAINT fk_devolucion_autorizado FOREIGN KEY (id_autorizado_por)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE detalle_devoluciones (
    id_detalle_devolucion INT AUTO_INCREMENT PRIMARY KEY,
    id_devolucion INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad DECIMAL(10, 2) NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    motivo_item VARCHAR(255),
    CONSTRAINT fk_detalle_devolucion FOREIGN KEY (id_devolucion)
        REFERENCES devoluciones(id_devolucion) ON DELETE CASCADE,
    CONSTRAINT fk_devolucion_producto FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
) ENGINE=InnoDB;

CREATE TABLE alertas_stock (
    id_alerta INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT NOT NULL,
    tipo_alerta ENUM('STOCK_BAJO', 'STOCK_AGOTADO', 'PROXIMO_AGOTARSE') NOT NULL,
    stock_actual INT NOT NULL,
    stock_minimo INT NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado ENUM('PENDIENTE', 'NOTIFICADA', 'RESUELTA') DEFAULT 'PENDIENTE',
    id_usuario_notificado INT,
    CONSTRAINT fk_alerta_producto FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto) ON DELETE CASCADE,
    CONSTRAINT fk_alerta_usuario FOREIGN KEY (id_usuario_notificado)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE sesiones (
    id_sesion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME,
    ip_address VARCHAR(45),
    token_sesion VARCHAR(255),
    estado ENUM('ACTIVA', 'EXPIRADA', 'CERRADA') DEFAULT 'ACTIVA',
    navegador VARCHAR(255),
    CONSTRAINT fk_sesion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE bitacora_acciones (
    id_bitacora INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    accion VARCHAR(100) NOT NULL,
    modulo VARCHAR(50) NOT NULL,
    descripcion TEXT,
    datos_anteriores JSON,
    datos_nuevos JSON,
    ip_address VARCHAR(45),
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resultado VARCHAR(50),
    CONSTRAINT fk_bitacora_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE configuraciones (
    id_configuracion INT AUTO_INCREMENT PRIMARY KEY,
    clave VARCHAR(100) NOT NULL UNIQUE,
    valor TEXT NOT NULL,
    descripcion VARCHAR(255),
    categoria VARCHAR(50) DEFAULT 'GENERAL',
    tipo_dato ENUM('STRING', 'INTEGER', 'DECIMAL', 'BOOLEAN') DEFAULT 'STRING',
    modificado_por INT,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_configuracion_usuario FOREIGN KEY (modificado_por)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Datos mínimos para explorar la aplicación. Cambia esta contraseña después del primer acceso.
INSERT INTO roles (nombre_rol, descripcion) VALUES
    ('ADMINISTRADOR', 'Acceso completo al sistema'),
    ('GERENTE', 'Gestión operativa y consulta de reportes'),
    ('CAJERO', 'Registro de ventas y consulta de productos');

-- Usuario: admin | Contraseña temporal: admin123
INSERT INTO usuarios (nombre_usuario, password, nombre, apellidos, email, id_rol) VALUES
    ('admin', '$2a$10$FhpbiaZmaO0PEZ5DgVa/EeHYI21b24L3ybnAE/7KamtFkSpbO5Eyu',
     'Administrador', 'Demo', 'admin@example.com', 1);

INSERT INTO categorias (nombre, descripcion) VALUES
    ('General', 'Categoría predeterminada para datos de demostración');

INSERT INTO configuraciones (clave, valor, descripcion, categoria, tipo_dato) VALUES
    ('sistema.nombre', 'PuntoVentaOCR', 'Nombre del sistema', 'GENERAL', 'STRING'),
    ('sistema.version', '1.0.0', 'Versión del sistema', 'GENERAL', 'STRING'),
    ('sistema.moneda', 'MXN', 'Moneda utilizada', 'GENERAL', 'STRING'),
    ('ventas.iva_porcentaje', '16.0', 'Porcentaje de IVA', 'VENTAS', 'DECIMAL'),
    ('ventas.numero_serie', 'VTA', 'Serie para las ventas', 'VENTAS', 'STRING'),
    ('ventas.mensaje_ticket', 'Gracias por su compra', 'Mensaje del ticket', 'VENTAS', 'STRING'),
    ('ventas.permitir_sin_stock', 'false', 'Permitir ventas sin existencias', 'VENTAS', 'BOOLEAN'),
    ('ocr.motor', 'Tesseract', 'Motor OCR utilizado', 'OCR', 'STRING'),
    ('ocr.validacion_automatica', 'true', 'Validación automática', 'OCR', 'BOOLEAN');
