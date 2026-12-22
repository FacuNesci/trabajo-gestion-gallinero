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
WHERE vendido = TRUE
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

CREATE OR REPLACE VIEW gallinero.v_ventas_por_tipo_maple AS
SELECT
    id_usuario,
    tipo_maple_pedido,
    COUNT(*) AS cantidad_pedidos,
    SUM(cantidad_maples) AS total_maples,
    SUM(cantidad_maples * precio_por_maple) AS ingreso_total
FROM gallinero.pedido
WHERE vendido = TRUE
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

CREATE OR REPLACE VIEW gallinero.v_balance_mensual AS
SELECT
    i.id_usuario,
    i.anio,
    i.mes,
    i.total_ingresos,
    COALESCE(a.precio_alimentos, 0) AS total_alimento,
    COALESCE(g.total_gastado, 0) AS total_gastos_generales,
    (i.total_ingresos - COALESCE(a.precio_alimentos, 0) - COALESCE(g.total_gastado, 0)) AS balance_neto
FROM gallinero.v_ingresos_mensuales i
LEFT JOIN gallinero.v_egresos_alimento_mensual a
    ON i.id_usuario = a.id_usuario AND i.anio = a.anio AND i.mes = a.mes
LEFT JOIN gallinero.v_gastos_generales_mensual g
    ON i.id_usuario = g.id_usuario AND i.anio = g.anio AND i.mes = g.mes
ORDER BY i.id_usuario, i.anio DESC, i.mes DESC;