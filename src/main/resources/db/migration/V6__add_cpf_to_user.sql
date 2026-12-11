BEGIN;

ALTER TABLE templatify_usuario
    ADD COLUMN IF NOT EXISTS cpf VARCHAR(11);

DO $$
BEGIN
    IF EXISTS (
        SELECT cpf
        FROM templatify_usuario
        WHERE cpf IS NOT NULL AND btrim(cpf) <> ''
        GROUP BY cpf
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'Existem CPFs duplicados; resolva-os antes de aplicar a restricao de unicidade';
    END IF;
END
$$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_templatify_usuario_cpf
    ON templatify_usuario (cpf)
    WHERE cpf IS NOT NULL AND btrim(cpf) <> '';

COMMIT;
