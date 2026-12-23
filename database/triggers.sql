SET search_path TO gallinero;

CREATE OR REPLACE FUNCTION gallinero.fn_actualizar_poblacion_lote()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_fecha_nacimiento DATE;
    v_cant_actual INT;
BEGIN
    IF TG_OP = 'INSERT' THEN
        SELECT fecha_nacimiento, cant_gallinas_actual
          INTO v_fecha_nacimiento, v_cant_actual
          FROM gallinero.lote
         WHERE id_usuario = NEW.id_usuario AND nro_lote = NEW.nro_lote;

        IF NEW.fecha_baja < v_fecha_nacimiento THEN
            RAISE EXCEPTION 'La fecha de baja (%) no puede ser anterior al nacimiento del lote (%)',
                NEW.fecha_baja, v_fecha_nacimiento;
        END IF;

        IF NEW.cantidad_bajas > v_cant_actual THEN
            RAISE EXCEPTION 'No se pueden dar de baja % gallinas: el lote solo tiene %',
                NEW.cantidad_bajas, v_cant_actual;
        END IF;

        UPDATE gallinero.lote
           SET cant_gallinas_actual = cant_gallinas_actual - NEW.cantidad_bajas
         WHERE id_usuario = NEW.id_usuario AND nro_lote = NEW.nro_lote;

        RETURN NEW;

    ELSIF TG_OP = 'DELETE' THEN
        UPDATE gallinero.lote
           SET cant_gallinas_actual = cant_gallinas_actual + OLD.cantidad_bajas
         WHERE id_usuario = OLD.id_usuario AND nro_lote = OLD.nro_lote;

        RETURN OLD;

    ELSIF TG_OP = 'UPDATE' THEN
        UPDATE gallinero.lote
           SET cant_gallinas_actual = cant_gallinas_actual + OLD.cantidad_bajas
         WHERE id_usuario = OLD.id_usuario AND nro_lote = OLD.nro_lote;

        SELECT fecha_nacimiento, cant_gallinas_actual
          INTO v_fecha_nacimiento, v_cant_actual
          FROM gallinero.lote
         WHERE id_usuario = NEW.id_usuario AND nro_lote = NEW.nro_lote;

        IF NEW.fecha_baja < v_fecha_nacimiento THEN
            RAISE EXCEPTION 'La fecha de baja (%) no puede ser anterior al nacimiento del lote (%)',
                NEW.fecha_baja, v_fecha_nacimiento;
        END IF;

        IF NEW.cantidad_bajas > v_cant_actual THEN
            RAISE EXCEPTION 'No se pueden dar de baja % gallinas: el lote solo tiene %',
                NEW.cantidad_bajas, v_cant_actual;
        END IF;

        UPDATE gallinero.lote
           SET cant_gallinas_actual = cant_gallinas_actual - NEW.cantidad_bajas
         WHERE id_usuario = NEW.id_usuario AND nro_lote = NEW.nro_lote;

        RETURN NEW;
    END IF;

    RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_baja_gallina_poblacion ON gallinero.baja_gallina;
CREATE TRIGGER trg_baja_gallina_poblacion
AFTER INSERT OR DELETE OR UPDATE
ON gallinero.baja_gallina
FOR EACH ROW
EXECUTE FUNCTION gallinero.fn_actualizar_poblacion_lote();


CREATE OR REPLACE FUNCTION gallinero.fn_validar_produccion_diaria()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_suma_maples NUMERIC(10, 2);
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

    v_maples_esperados := ROUND(NEW.cantidad_huevos / 30.0, 2);

    IF NEW.cantidad_maples IS NULL OR NEW.cantidad_maples = 0 THEN
        NEW.cantidad_maples := v_maples_esperados;
    ELSIF NEW.cantidad_maples <> v_maples_esperados THEN
        RAISE EXCEPTION 'La cantidad de maples (%) no coincide con los huevos recolectados (% / 30 = %)',
            NEW.cantidad_maples, NEW.cantidad_huevos, v_maples_esperados;
    END IF;

    v_suma_maples := NEW.cantidad_jumbo
                   + NEW.cantidad_extra
                   + NEW.cantidad_grande
                   + NEW.cantidad_mediano
                   + NEW.cantidad_medianito
                   + NEW.cantidad_prepostura;

    IF v_suma_maples > NEW.cantidad_maples THEN
        RAISE EXCEPTION 'La suma de maples clasificados por tamaño (%) supera el total de maples (%)',
            v_suma_maples, NEW.cantidad_maples;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_produccion_validar ON gallinero.produccion;
CREATE TRIGGER trg_produccion_validar
BEFORE INSERT OR UPDATE
ON gallinero.produccion
FOR EACH ROW
EXECUTE FUNCTION gallinero.fn_validar_produccion_diaria();
