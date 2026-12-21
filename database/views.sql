-- Active: 1791034390859@@127.0.0.1@5432@postgres@gallinero
SET search_path TO gallinero;
CREATE OR REPLACE VIEW gallinero.v_ingresos_mensuales AS
SELECT
    EXTRACT(YEAR FROM fecha_pedido) AS anio,
    EXTRACT(MONTH FROM fecha_pedido) AS mes,
    COUNT(*) AS cantidad_pedidos,
    SUM(cantidad_maples * precio_por_maple) AS total_ingresos,
    SUM(cantidad_maples) AS total_maples
FROM gallinero.pedido
WHERE vendido = TRUE
GROUP BY EXTRACT(YEAR FROM fecha_pedido), EXTRACT(MONTH FROM fecha_pedido)
ORDER BY anio, mes;


CREATE OR REPLACE VIEW gallinero.v_egresos_alimento_mensual AS
SELECT  
    EXTRACT(YEAR FROM fecha_compra) AS anio,
    EXTRACT(MONTH FROM fecha_compra) AS mes,
    COUNT(*) AS cantidad_compras,  
    SUM(cantidad_bolsas) AS suma_bolsas,
    SUM(cantidad_bolsas * precio_por_bolsa) AS precio_alimentos
FROM gallinero.compra_alimento
GROUP BY EXTRACT(YEAR FROM fecha_compra), EXTRACT(MONTH FROM fecha_compra) 
ORDER BY anio, mes;


CREATE OR REPLACE VIEW gallinero.v_gastos_generales_mensual AS
SELECT 
    EXTRACT(YEAR FROM fecha_gasto) AS anio,
    EXTRACT(MONTH FROM fecha_gasto) AS mes,
    COUNT(*) AS cantidad_registros,
    SUM(monto) AS total_gastado
FROM gallinero.gasto_general
GROUP BY EXTRACT(YEAR FROM fecha_gasto), EXTRACT(MONTH FROM fecha_gasto)
ORDER BY anio, mes;


CREATE OR REPLACE VIEW gallinero.v_ventas_por_tipo_maple AS
SELECT
    tipo_maple_pedido,
    COUNT(*) AS cantidad_pedidos,
    SUM(cantidad_maples) AS total_maples,
    SUM(cantidad_maples * precio_por_maple) AS ingreso_total
FROM gallinero.pedido
WHERE vendido = TRUE
GROUP BY tipo_maple_pedido
ORDER BY ingreso_total DESC;


DROP VIEW IF EXISTS gallinero.v_resumen_productivo_por_lote;

CREATE VIEW gallinero.v_resumen_productivo_por_lote AS
SELECT l.nro_lote, l.fecha_nacimiento, l.raza, l.cantidad_gallinas_inicial, l.cant_gallinas_actual,
    COUNT(p.*) AS cant_registrados,
    SUM(p.cantidad_huevos) AS cant_huvos,
    SUM(p.cantidad_maples) AS cant_maples,
    AVG(p.cantidad_huevos) AS promedio_huevos
FROM gallinero.lote l
INNER JOIN gallinero.produccion p ON l.nro_lote = p.nro_lote
GROUP BY l.nro_lote, l.fecha_nacimiento, l.raza, l.cantidad_gallinas_inicial, l.cant_gallinas_actual
ORDER BY l.nro_lote;


CREATE OR REPLACE VIEW gallinero.v_estado_sanitario_lotes AS
SELECT l.nro_lote, l.cantidad_gallinas_inicial, l.cant_gallinas_actual,
    COUNT(b.id_baja) AS eventos_baja, 
    SUM(b.cantidad_bajas) AS total_bajas
FROM gallinero.lote l
LEFT JOIN gallinero.baja_gallina b ON l.nro_lote = b.nro_lote
GROUP BY l.nro_lote, l.cantidad_gallinas_inicial, l.cant_gallinas_actual
ORDER BY l.nro_lote;


CREATE OR REPLACE VIEW gallinero.v_balance_mensual AS
SELECT i.anio, i.mes, i.total_ingresos, a.precio_alimentos 
        AS total_alimento, g.total_gastado AS total_gastos_generales,
    (i.total_ingresos - a.precio_alimentos - g.total_gastado) AS balance_neto
FROM gallinero.v_ingresos_mensuales i
LEFT JOIN gallinero.v_egresos_alimento_mensual a
    ON i.anio = a.anio AND i.mes = a.mes
LEFT JOIN gallinero.v_gastos_generales_mensual g
    ON i.anio = g.anio AND i.mes = g.mes
ORDER BY i.anio DESC, i.mes DESC;