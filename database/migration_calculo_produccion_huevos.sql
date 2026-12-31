SET search_path TO gallinero;

CREATE OR REPLACE FUNCTION gallinero.fn_validar_produccion_diaria()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_suma_huevos INT;
    v_fecha_nacimiento DATE;
    v_maples_esperados NUMERIC(10, 2);
BEGIN
    SELECT fecha_nacimiento
      INTO v_fecha_nacimiento
      FROM gallinero.lote
     WHERE id_usuario = NEW.id_usuario AND nro_lote = NEW.nro_lote;

    IF NEW.fecha_produccion < v_fecha_nacimiento THEN
        RAISE EXCEPTION 'La fecha de producción (%) no puede ser anterior al nacimiento del lote (%)',
            NEW.fecha_produccion, v_fecha_nacimiento;
    END IF;

    v_suma_huevos := NEW.cantidad_jumbo
                   + NEW.cantidad_extra
                   + NEW.cantidad_grande
                   + NEW.cantidad_mediano
                   + NEW.cantidad_medianito
                   + NEW.cantidad_prepostura;

    IF NEW.cantidad_huevos <> v_suma_huevos THEN
        RAISE EXCEPTION 'La cantidad de huevos (%) no coincide con la suma de los huevos por tamaño (%)',
            NEW.cantidad_huevos, v_suma_huevos;
    END IF;

    v_maples_esperados := ROUND(NEW.cantidad_huevos / 30.0, 2);

    IF NEW.cantidad_maples IS DISTINCT FROM v_maples_esperados THEN
        RAISE EXCEPTION 'La cantidad de maples (%) no coincide con los huevos recolectados (% / 30 = %)',
            NEW.cantidad_maples, NEW.cantidad_huevos, v_maples_esperados;
    END IF;

    RETURN NEW;
END;
$$;

UPDATE gallinero.produccion
SET cantidad_jumbo = cantidad_jumbo * 30,
    cantidad_extra = cantidad_extra * 30,
    cantidad_grande = cantidad_grande * 30,
    cantidad_mediano = cantidad_mediano * 30,
    cantidad_medianito = cantidad_medianito * 30,
    cantidad_prepostura = cantidad_prepostura * 30
WHERE (cantidad_jumbo + cantidad_extra + cantidad_grande + cantidad_mediano + cantidad_medianito + cantidad_prepostura) = cantidad_maples
  AND cantidad_maples > 0
  AND (cantidad_jumbo + cantidad_extra + cantidad_grande + cantidad_mediano + cantidad_medianito + cantidad_prepostura) <> cantidad_huevos;

UPDATE gallinero.produccion
SET cantidad_huevos = cantidad_jumbo
                     + cantidad_extra
                     + cantidad_grande
                     + cantidad_mediano
                     + cantidad_medianito
                     + cantidad_prepostura,
    cantidad_maples = ROUND((cantidad_jumbo
                           + cantidad_extra
                           + cantidad_grande
                           + cantidad_mediano
                           + cantidad_medianito
                           + cantidad_prepostura) / 30.0, 2);
