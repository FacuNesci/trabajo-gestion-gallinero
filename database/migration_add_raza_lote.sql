-- Migración para bases existentes: agrega la columna raza a gallinero.lote
SET search_path TO gallinero;

ALTER TABLE gallinero.lote
    ADD COLUMN IF NOT EXISTS raza VARCHAR(50);

UPDATE gallinero.lote
SET raza = 'RHODE_ISLAND_RED'
WHERE nro_lote = 1 AND raza IS NULL;

UPDATE gallinero.lote
SET raza = 'LOHMANN_BROWN'
WHERE raza IS NULL;

ALTER TABLE gallinero.lote
    ALTER COLUMN raza SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_lote_raza'
          AND conrelid = 'gallinero.lote'::regclass
    ) THEN
        ALTER TABLE gallinero.lote
            ADD CONSTRAINT chk_lote_raza CHECK (raza IN ('RHODE_ISLAND_RED', 'LOHMANN_BROWN'));
    END IF;
END;
$$;
