SET search_path TO gallinero;

INSERT INTO lote (nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual, raza)
VALUES (1, '2026-07-22', 700, 700, 'RHODE_ISLAND_RED')
ON CONFLICT (nro_lote) DO NOTHING;

INSERT INTO lote (nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual, raza)
VALUES (2, '2026-08-15', 800, 800, 'LOHMANN_BROWN')
ON CONFLICT (nro_lote) DO NOTHING;

INSERT INTO produccion (fecha_produccion, nro_lote, cantidad_maples, cantidad_huevos, maples_grande, maples_extra)
VALUES ('2026-12-02', 1, 0, 600, 13.33, 6.67)
ON CONFLICT (fecha_produccion, nro_lote) DO NOTHING;
