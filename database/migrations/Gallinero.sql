-- Esquema del sistema de gestión avícola
CREATE SCHEMA IF NOT EXISTS gallinero;
SET search_path TO gallinero;

CREATE DOMAIN tipo_maple AS VARCHAR(15)
    CHECK (VALUE IN ('prepostura', 'medianito', 'mediano', 'grande', 'extra', 'jumbo'));

CREATE TABLE lote (
    nro_lote INT PRIMARY KEY,
    fecha_nacimiento DATE NOT NULL,
    cantidad_gallinas_inicial INT NOT NULL CHECK (cantidad_gallinas_inicial > 0),
    cant_gallinas_actual INT NOT NULL CHECK (cant_gallinas_actual >= 0)
);

CREATE TABLE produccion (
    fecha_produccion DATE PRIMARY KEY,
    nro_lote INT NOT NULL,
    cantidad_maples NUMERIC(10, 2) NOT NULL CHECK (cantidad_maples >= 0),
    cantidad_huevos INT NOT NULL CHECK (cantidad_huevos >= 0),
    huevos_rotos INT NOT NULL DEFAULT 0 CHECK (huevos_rotos >= 0),
    cantidad_jumbo INT NOT NULL DEFAULT 0 CHECK (cantidad_jumbo >= 0),
    cantidad_extra INT NOT NULL DEFAULT 0 CHECK (cantidad_extra >= 0),
    cantidad_grande INT NOT NULL DEFAULT 0 CHECK (cantidad_grande >= 0),
    cantidad_mediano INT NOT NULL DEFAULT 0 CHECK (cantidad_mediano >= 0),
    cantidad_medianito INT NOT NULL DEFAULT 0 CHECK (cantidad_medianito >= 0),
    cantidad_prepostura INT NOT NULL DEFAULT 0 CHECK (cantidad_prepostura >= 0),
    CONSTRAINT fk_produccion_lote FOREIGN KEY (nro_lote)
        REFERENCES lote(nro_lote) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE baja_gallina (
    id_baja INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nro_lote INT NOT NULL,
    fecha_baja DATE NOT NULL,
    cantidad_bajas INT NOT NULL CHECK (cantidad_bajas > 0),
    motivo VARCHAR(100),
    CONSTRAINT fk_baja_lote FOREIGN KEY (nro_lote)
        REFERENCES lote(nro_lote) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE vacunacion (
    id_vacunacion INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nro_lote INT NOT NULL,
    fecha_vacunacion DATE NOT NULL,
    tipo_vacuna VARCHAR(50) NOT NULL,
    dosis_o_via VARCHAR(50),
    proxima_fecha DATE,
    observaciones TEXT,
    CONSTRAINT fk_vacunacion_lote FOREIGN KEY (nro_lote)
        REFERENCES lote(nro_lote) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE compra_alimento (
    id_compra INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fecha_compra DATE NOT NULL,
    tipo_alimento VARCHAR(50) NOT NULL DEFAULT 'Ponedora',
    cantidad_bolsas INT NOT NULL CHECK (cantidad_bolsas > 0),
    precio_por_bolsa NUMERIC(10, 2) NOT NULL CHECK (precio_por_bolsa >= 0),
    proveedor VARCHAR(50)
);

CREATE TABLE venta (
    id_venta INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fecha_venta DATE NOT NULL,
    cantidad_maples NUMERIC(10, 2) NOT NULL CHECK (cantidad_maples > 0),
    tipo_maple_venta tipo_maple NOT NULL,
    precio_por_maple NUMERIC(10, 2) NOT NULL CHECK (precio_por_maple >= 0),
    cliente VARCHAR(50)
);

CREATE TABLE gasto_general (
    id_gasto INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fecha_gasto DATE NOT NULL,
    descripcion_gasto VARCHAR(100) NOT NULL,
    monto NUMERIC(10, 2) NOT NULL CHECK (monto > 0)
);