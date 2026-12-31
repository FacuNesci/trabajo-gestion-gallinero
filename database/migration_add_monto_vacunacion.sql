-- Migración: monto de vacunación y su integración en egresos/balance mensual
SET search_path TO gallinero;

BEGIN;

ALTER TABLE gallinero.vacunacion
    ADD COLUMN IF NOT EXISTS monto NUMERIC(12, 2) NOT NULL DEFAULT 0;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_vacunacion_monto'
          AND conrelid = 'gallinero.vacunacion'::regclass
    ) THEN
        ALTER TABLE gallinero.vacunacion
            ADD CONSTRAINT chk_vacunacion_monto CHECK (monto >= 0);
    END IF;
END
$$;

CREATE OR REPLACE VIEW gallinero.v_egresos_vacunacion_mensual AS
SELECT
    id_usuario,
    EXTRACT(YEAR FROM fecha_vacunacion) AS anio,
    EXTRACT(MONTH FROM fecha_vacunacion) AS mes,
    COUNT(*) AS cantidad_vacunaciones,
    SUM(monto) AS total_vacunacion
FROM gallinero.vacunacion
GROUP BY id_usuario, EXTRACT(YEAR FROM fecha_vacunacion), EXTRACT(MONTH FROM fecha_vacunacion)
ORDER BY id_usuario, anio, mes;

DROP VIEW IF EXISTS gallinero.v_balance_mensual;

CREATE VIEW gallinero.v_balance_mensual AS
WITH periodos AS (
    SELECT id_usuario, anio, mes FROM gallinero.v_ingresos_mensuales
    UNION
    SELECT id_usuario, anio, mes FROM gallinero.v_egresos_alimento_mensual
    UNION
    SELECT id_usuario, anio, mes FROM gallinero.v_gastos_generales_mensual
    UNION
    SELECT id_usuario, anio, mes FROM gallinero.v_egresos_vacunacion_mensual
)
SELECT
    p.id_usuario,
    p.anio,
    p.mes,
    COALESCE(i.total_ingresos, 0) AS total_ingresos,
    COALESCE(a.precio_alimentos, 0) AS total_alimento,
    COALESCE(g.total_gastado, 0) AS total_gastos_generales,
    COALESCE(v.total_vacunacion, 0) AS total_vacunacion,
    (
        COALESCE(i.total_ingresos, 0)
        - COALESCE(a.precio_alimentos, 0)
        - COALESCE(g.total_gastado, 0)
        - COALESCE(v.total_vacunacion, 0)
    ) AS balance_neto
FROM periodos p
LEFT JOIN gallinero.v_ingresos_mensuales i
    ON p.id_usuario = i.id_usuario AND p.anio = i.anio AND p.mes = i.mes
LEFT JOIN gallinero.v_egresos_alimento_mensual a
    ON p.id_usuario = a.id_usuario AND p.anio = a.anio AND p.mes = a.mes
LEFT JOIN gallinero.v_gastos_generales_mensual g
    ON p.id_usuario = g.id_usuario AND p.anio = g.anio AND p.mes = g.mes
LEFT JOIN gallinero.v_egresos_vacunacion_mensual v
    ON p.id_usuario = v.id_usuario AND p.anio = v.anio AND p.mes = v.mes
ORDER BY p.id_usuario, p.anio DESC, p.mes DESC;

COMMIT;
