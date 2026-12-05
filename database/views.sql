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

