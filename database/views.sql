-- Active: 1791034390859@@127.0.0.1@5432@postgres@gallinero
SET search_path TO gallinero;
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

CREATE OR REPLACE VIEW gallinero.v_egresos_alimento_mensual AS
SELECT
    id_usuario,
    EXTRACT(YEAR FROM fecha_compra) AS anio,
    EXTRACT(MONTH FROM fecha_compra) AS mes,
    COUNT(*) AS cantidad_compras,
    SUM(cantidad_bolsas) AS suma_bolsas,
    SUM(cantidad_bolsas * precio_por_bolsa) AS precio_alimentos
FROM gallinero.compra_alimento
GROUP BY id_usuario, EXTRACT(YEAR FROM fecha_compra), EXTRACT(MONTH FROM fecha_compra)
ORDER BY id_usuario, anio, mes;

CREATE OR REPLACE VIEW gallinero.v_gastos_generales_mensual AS
SELECT
    id_usuario,
    EXTRACT(YEAR FROM fecha_gasto) AS anio,
    EXTRACT(MONTH FROM fecha_gasto) AS mes,
    COUNT(*) AS cantidad_registros,
    SUM(monto) AS total_gastado
FROM gallinero.gasto_general
GROUP BY id_usuario, EXTRACT(YEAR FROM fecha_gasto), EXTRACT(MONTH FROM fecha_gasto)
ORDER BY id_usuario, anio, mes;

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

CREATE OR REPLACE VIEW gallinero.v_resumen_productivo_por_lote AS
SELECT
    l.id_usuario,
    l.nro_lote,
    l.fecha_nacimiento,
    l.raza,
    l.cantidad_gallinas_inicial,
    l.cant_gallinas_actual,
    COUNT(p.*) AS cant_registrados,
    SUM(p.cantidad_huevos) AS cant_huvos,
    SUM(p.cantidad_maples) AS cant_maples,
    AVG(p.cantidad_huevos) AS promedio_huevos
FROM gallinero.lote l
INNER JOIN gallinero.produccion p
    ON l.id_usuario = p.id_usuario AND l.nro_lote = p.nro_lote
GROUP BY l.id_usuario, l.nro_lote, l.fecha_nacimiento, l.raza, l.cantidad_gallinas_inicial, l.cant_gallinas_actual
ORDER BY l.id_usuario, l.nro_lote;

CREATE OR REPLACE VIEW gallinero.v_estado_sanitario_lotes AS
SELECT
    l.id_usuario,
    l.nro_lote,
    l.cantidad_gallinas_inicial,
    l.cant_gallinas_actual,
    COUNT(b.id_baja) AS eventos_baja,
    SUM(b.cantidad_bajas) AS total_bajas
FROM gallinero.lote l
LEFT JOIN gallinero.baja_gallina b
    ON l.id_usuario = b.id_usuario AND l.nro_lote = b.nro_lote
GROUP BY l.id_usuario, l.nro_lote, l.cantidad_gallinas_inicial, l.cant_gallinas_actual
ORDER BY l.id_usuario, l.nro_lote;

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