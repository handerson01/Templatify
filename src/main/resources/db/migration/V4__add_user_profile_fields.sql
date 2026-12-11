BEGIN;

ALTER TABLE templatify_usuario
    ADD COLUMN IF NOT EXISTS nome VARCHAR(120),
    ADD COLUMN IF NOT EXISTS email VARCHAR(150),
    ADD COLUMN IF NOT EXISTS telefone VARCHAR(20);

DO $$
BEGIN
    IF EXISTS (
        SELECT lower(email)
        FROM templatify_usuario
        WHERE email IS NOT NULL AND btrim(email) <> ''
        GROUP BY lower(email)
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'Existem e-mails duplicados; resolva-os antes de aplicar a restricao de unicidade';
    END IF;
END
$$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_templatify_usuario_email_lower
    ON templatify_usuario (lower(email))
    WHERE email IS NOT NULL AND btrim(email) <> '';

COMMIT;
