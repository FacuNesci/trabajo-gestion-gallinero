-- Migración para bases existentes: reemplaza pedido.vendido por pedido.estado
SET search_path TO gallinero;

BEGIN;

ALTER TABLE gallinero.pedido
    ADD COLUMN IF NOT EXISTS estado VARCHAR(10) NOT NULL DEFAULT 'PENDIENTE';

UPDATE gallinero.pedido
SET estado = 'VENDIDO'
WHERE vendido = TRUE;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_pedido_estado'
          AND conrelid = 'gallinero.pedido'::regclass
    ) THEN
        ALTER TABLE gallinero.pedido
            ADD CONSTRAINT chk_pedido_estado
            CHECK (estado IN ('PENDIENTE', 'ENTREGADO', 'VENDIDO'));
    END IF;
END;
$$;

CREATE OR REPLACE VIEW gallinero.v_ingresos_mensuales AS
SELECT
    id_usuario,
    EXTRACT(YEAR FROM fecha_pedido) AS anio,
    EXTRACT(MONTH FROM fecha_pedido) AS mes,
    COUNT(*) AS cantidad_pedidos,
    SUM(cantidad_maples * precio_por_maple) AS total_ingresos,
    SUM(cantidad_maples) AS total_maples
FROM gallinero.pedido
WHERE estado = 'VENDIDO'
GROUP BY id_usuario, EXTRACT(YEAR FROM fecha_pedido), EXTRACT(MONTH FROM fecha_pedido)
ORDER BY id_usuario, anio, mes;

CREATE OR REPLACE VIEW gallinero.v_ventas_por_tipo_maple AS
SELECT
    id_usuario,
    tipo_maple_pedido,
    COUNT(*) AS cantidad_pedidos,
    SUM(cantidad_maples) AS total_maples,
    SUM(cantidad_maples * precio_por_maple) AS ingreso_total
FROM gallinero.pedido
WHERE estado = 'VENDIDO'
GROUP BY id_usuario, tipo_maple_pedido
ORDER BY id_usuario, ingreso_total DESC;

DROP INDEX IF EXISTS gallinero.idx_pedido_vendido;

ALTER TABLE gallinero.pedido
    DROP COLUMN IF EXISTS vendido;

CREATE INDEX IF NOT EXISTS idx_pedido_estado
    ON gallinero.pedido (estado);

COMMIT;
