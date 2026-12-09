SET client_encoding TO 'UTF8';

CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    bloqueado BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    rol_id BIGINT NOT NULL REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS bitacora (
    id BIGSERIAL PRIMARY KEY,
    accion VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    ip_cliente VARCHAR(45) NOT NULL,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id BIGINT REFERENCES usuarios(id)
);

ALTER TABLE bitacora
    ALTER COLUMN ip_cliente SET NOT NULL;

CREATE TABLE IF NOT EXISTS productos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500),
    precio NUMERIC(10,2) NOT NULL,
    stock INTEGER NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS colecciones (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(1000),
    categoria VARCHAR(100),
    imagen_url VARCHAR(500),
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS exposiciones (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descripcion VARCHAR(1000) NOT NULL,
    ubicacion VARCHAR(150),
    fecha_inicio DATE,
    fecha_fin DATE,
    imagen_url VARCHAR(500),
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS solicitudes_cliente (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    estado VARCHAR(30) NOT NULL,
    observaciones VARCHAR(1000),
    fecha_solicitud TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_revision TIMESTAMP,
    revisado_por BIGINT REFERENCES usuarios(id)
);

ALTER TABLE solicitudes_cliente
    ALTER COLUMN observaciones TYPE VARCHAR(1000);

CREATE TABLE IF NOT EXISTS compras (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    fecha_compra TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total NUMERIC(10,2) NOT NULL,
    estado VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS detalles_compra (
    id BIGSERIAL PRIMARY KEY,
    compra_id BIGINT NOT NULL REFERENCES compras(id),
    producto_id BIGINT NOT NULL REFERENCES productos(id),
    cantidad INTEGER NOT NULL,
    precio_unitario NUMERIC(10,2) NOT NULL,
    subtotal NUMERIC(10,2) NOT NULL
);

INSERT INTO roles(nombre) VALUES ('ADMINISTRADOR')
ON CONFLICT (nombre) DO NOTHING;
INSERT INTO roles(nombre) VALUES ('EMPLEADO')
ON CONFLICT (nombre) DO NOTHING;
INSERT INTO roles(nombre) VALUES ('CLIENTE')
ON CONFLICT (nombre) DO NOTHING;

-- Cuenta temporal para pruebas; cambia su contraseña después del primer acceso.
INSERT INTO usuarios (
    nombres, apellidos, correo, password, bloqueado, activo, rol_id
)
SELECT
    'Administrador',
    'Museo',
    'admin@museo.local',
    '$2a$10$FnVI3gAhUTbhCj8977rYZOQioALrf4ZrIGqOgFQAvh9tWhjHPvpLe',
    FALSE,
    TRUE,
    id
FROM roles
WHERE nombre = 'ADMINISTRADOR'
ON CONFLICT (correo) DO NOTHING;

INSERT INTO productos (nombre, descripcion, precio, stock, activo)
SELECT datos.nombre, datos.descripcion, datos.precio, datos.stock, TRUE
FROM (VALUES
    (U&'Gu\00EDa ilustrada del museo', 'Recorrido ilustrado por las colecciones del museo.', 12.50, 25),
    ('Taza conmemorativa', U&'Taza con dise\00F1o inspirado en el museo.', 9.99, 30),
    (U&'L\00E1mina de colecci\00F3n', U&'L\00E1mina impresa de una pieza destacada de la colecci\00F3n.', 7.50, 20)
) AS datos(nombre, descripcion, precio, stock)
WHERE NOT EXISTS (
    SELECT 1
    FROM productos existente
    WHERE existente.nombre = datos.nombre
);

INSERT INTO productos (nombre, descripcion, precio, stock, activo)
SELECT datos.nombre, datos.descripcion, datos.precio, datos.stock, TRUE
FROM (VALUES
    ('Postal del museo', 'Postal ilustrada para llevar un recuerdo del museo.', 2.50, 50),
    ('Llavero conmemorativo', U&'Llavero con dise\00F1o inspirado en las colecciones.', 4.75, 40),
    ('Cuaderno de explorador', 'Cuaderno para notas y dibujos durante la visita.', 6.25, 35),
    (U&'R\00E9plica de f\00F3sil', U&'R\00E9plica decorativa de un f\00F3sil de la colecci\00F3n.', 18.00, 10),
    ('Kit de actividades infantiles', 'Kit educativo de actividades para visitar el museo.', 8.50, 15)
) AS datos(nombre, descripcion, precio, stock)
WHERE NOT EXISTS (
    SELECT 1
    FROM productos existente
    WHERE existente.nombre = datos.nombre
);
