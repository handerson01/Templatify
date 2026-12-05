BEGIN;

ALTER TABLE templatify_usuario
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'ATIVA';

UPDATE templatify_usuario
SET status = 'ATIVA'
WHERE status IS NULL;

ALTER TABLE templatify_usuario
    ALTER COLUMN status SET DEFAULT 'ATIVA',
    ALTER COLUMN status SET NOT NULL;

ALTER TABLE templatify_usuario_perfil
    DROP CONSTRAINT IF EXISTS templatify_usuario_perfil_perfil_check;

ALTER TABLE templatify_usuario_perfil
    ADD CONSTRAINT templatify_usuario_perfil_perfil_check
    CHECK (perfil IN ('ADM', 'CRIADOR', 'CLIENTE'));

SELECT setval(
    pg_get_serial_sequence('criador', 'id'),
    COALESCE(MAX(id), 1),
    MAX(id) IS NOT NULL
)
FROM criador;

COMMIT;
