-- Esquema del sistema de gestión avícola (multiusuario)
CREATE SCHEMA IF NOT EXISTS gallinero;
SET search_path TO gallinero;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_type t
        JOIN pg_namespace n ON n.oid = t.typnamespace
        WHERE t.typname = 'tipo_maple' AND n.nspname = 'gallinero'
    ) THEN
        CREATE DOMAIN gallinero.tipo_maple AS VARCHAR(15)
            CHECK (VALUE IN ('prepostura', 'medianito', 'mediano', 'grande', 'extra', 'jumbo'));
    END IF;
END;
$$;

CREATE TABLE IF NOT EXISTS gallinero.usuario (
    id_usuario INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS gallinero.lote (
    nro_lote INT NOT NULL,
    id_usuario INT NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    cantidad_gallinas_inicial INT NOT NULL CHECK (cantidad_gallinas_inicial > 0),
    cant_gallinas_actual INT NOT NULL CHECK (cant_gallinas_actual >= 0),
    raza VARCHAR(50),
    PRIMARY KEY (id_usuario, nro_lote),
    CONSTRAINT fk_lote_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.produccion (
    fecha_produccion DATE NOT NULL,
    nro_lote INT NOT NULL,
    id_usuario INT NOT NULL,
    cantidad_maples NUMERIC(10, 2) NOT NULL CHECK (cantidad_maples >= 0),
    cantidad_huevos INT NOT NULL CHECK (cantidad_huevos >= 0),
    huevos_rotos INT NOT NULL DEFAULT 0 CHECK (huevos_rotos >= 0),
    cantidad_jumbo INT NOT NULL DEFAULT 0 CHECK (cantidad_jumbo >= 0),
    cantidad_extra INT NOT NULL DEFAULT 0 CHECK (cantidad_extra >= 0),
    cantidad_grande INT NOT NULL DEFAULT 0 CHECK (cantidad_grande >= 0),
    cantidad_mediano INT NOT NULL DEFAULT 0 CHECK (cantidad_mediano >= 0),
    cantidad_medianito INT NOT NULL DEFAULT 0 CHECK (cantidad_medianito >= 0),
    cantidad_prepostura INT NOT NULL DEFAULT 0 CHECK (cantidad_prepostura >= 0),
    PRIMARY KEY (id_usuario, fecha_produccion, nro_lote),
    CONSTRAINT fk_produccion_lote FOREIGN KEY (id_usuario, nro_lote)
        REFERENCES gallinero.lote(id_usuario, nro_lote) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_produccion_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.baja_gallina (
    id_baja INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nro_lote INT NOT NULL,
    id_usuario INT NOT NULL,
    fecha_baja DATE NOT NULL,
    cantidad_bajas INT NOT NULL CHECK (cantidad_bajas > 0),
    motivo VARCHAR(100),
    CONSTRAINT fk_baja_lote FOREIGN KEY (id_usuario, nro_lote)
        REFERENCES gallinero.lote(id_usuario, nro_lote) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_baja_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.vacunacion (
    id_vacunacion INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nro_lote INT NOT NULL,
    id_usuario INT NOT NULL,
    fecha_vacunacion DATE NOT NULL,
    tipo_vacuna VARCHAR(50) NOT NULL,
    dosis_o_via VARCHAR(50),
    proxima_fecha DATE,
    observaciones TEXT,
    monto NUMERIC(12, 2) NOT NULL DEFAULT 0,
    CONSTRAINT chk_vacunacion_monto CHECK (monto >= 0),
    CONSTRAINT fk_vacunacion_lote FOREIGN KEY (id_usuario, nro_lote)
        REFERENCES gallinero.lote(id_usuario, nro_lote) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_vacunacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.compra_alimento (
    id_compra INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_usuario INT NOT NULL,
    fecha_compra DATE NOT NULL,
    tipo_alimento VARCHAR(50) NOT NULL DEFAULT 'Ponedora',
    cantidad_bolsas INT NOT NULL CHECK (cantidad_bolsas > 0),
    precio_por_bolsa NUMERIC(10, 2) NOT NULL CHECK (precio_por_bolsa >= 0),
    proveedor VARCHAR(50),
    CONSTRAINT fk_compra_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.gasto_general (
    id_gasto INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_usuario INT NOT NULL,
    fecha_gasto DATE NOT NULL,
    descripcion_gasto VARCHAR(100) NOT NULL,
    monto NUMERIC(10, 2) NOT NULL CHECK (monto > 0),
    CONSTRAINT fk_gasto_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.pedido (
    id_pedido INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_usuario INT NOT NULL,
    fecha_pedido DATE NOT NULL,
    fecha_entrega DATE,
    cantidad_maples NUMERIC(10, 2) NOT NULL CHECK (cantidad_maples > 0),
    tipo_maple_pedido gallinero.tipo_maple NOT NULL,
    precio_por_maple NUMERIC(10, 2) NOT NULL CHECK (precio_por_maple >= 0),
    cliente VARCHAR(50),
    estado VARCHAR(10) NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT chk_pedido_estado CHECK (estado IN ('PENDIENTE', 'ENTREGADO', 'VENDIDO')),
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (id_usuario)
        REFERENCES gallinero.usuario(id_usuario) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gallinero.venta (
    id_venta INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fecha_venta DATE NOT NULL,
    cantidad_maples NUMERIC(10, 2) NOT NULL CHECK (cantidad_maples > 0),
    tipo_maple_venta gallinero.tipo_maple NOT NULL,
    precio_por_maple NUMERIC(10, 2) NOT NULL CHECK (precio_por_maple >= 0),
    cliente VARCHAR(50)
);

-- Índices
CREATE INDEX IF NOT EXISTS idx_pedido_usuario_fecha
    ON gallinero.pedido (id_usuario, fecha_pedido);
CREATE INDEX IF NOT EXISTS idx_pedido_fecha
    ON gallinero.pedido (fecha_pedido);
CREATE INDEX IF NOT EXISTS idx_pedido_estado
    ON gallinero.pedido (estado);

CREATE INDEX IF NOT EXISTS idx_produccion_usuario_lote
    ON gallinero.produccion (id_usuario, nro_lote);
CREATE INDEX IF NOT EXISTS idx_produccion_lote
    ON gallinero.produccion (nro_lote);

CREATE INDEX IF NOT EXISTS idx_baja_gallina_usuario_lote
    ON gallinero.baja_gallina (id_usuario, nro_lote);
CREATE INDEX IF NOT EXISTS idx_baja_gallina_lote
    ON gallinero.baja_gallina (nro_lote);
CREATE INDEX IF NOT EXISTS idx_baja_gallina_fecha
    ON gallinero.baja_gallina (fecha_baja);

CREATE INDEX IF NOT EXISTS idx_vacunacion_usuario_lote
    ON gallinero.vacunacion (id_usuario, nro_lote);
CREATE INDEX IF NOT EXISTS idx_vacunacion_lote
    ON gallinero.vacunacion (nro_lote);
CREATE INDEX IF NOT EXISTS idx_vacunacion_fecha
    ON gallinero.vacunacion (fecha_vacunacion);

CREATE INDEX IF NOT EXISTS idx_compra_alimento_usuario_fecha
    ON gallinero.compra_alimento (id_usuario, fecha_compra);
CREATE INDEX IF NOT EXISTS idx_compra_alimento_fecha
    ON gallinero.compra_alimento (fecha_compra);

CREATE INDEX IF NOT EXISTS idx_gasto_general_usuario_fecha
    ON gallinero.gasto_general (id_usuario, fecha_gasto);
CREATE INDEX IF NOT EXISTS idx_gasto_general_fecha
    ON gallinero.gasto_general (fecha_gasto);