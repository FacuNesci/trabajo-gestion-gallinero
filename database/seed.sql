SET search_path TO gallinero;

INSERT INTO lote (nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual)
VALUES (1, '2026-07-22', 700, 700)
ON CONFLICT (nro_lote) DO NOTHING;

INSERT INTO produccion (fecha_produccion, nro_lote, cantidad_maples, cantidad_huevos, cantidad_grande, cantidad_extra)
VALUES ('2026-12-02', 1, 0, 600, 400, 200)
ON CONFLICT (fecha_produccion, nro_lote) DO NOTHING;
