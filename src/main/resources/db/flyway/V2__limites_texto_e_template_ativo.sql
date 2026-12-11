DO $$
DECLARE
    campo RECORD;
    tipo TEXT;
    tamanho INTEGER;
BEGIN
    IF EXISTS (SELECT 1 FROM template WHERE ativo IS NULL) THEN
        RAISE EXCEPTION 'Existem templates sem status; defina ativo antes de executar esta migracao';
    END IF;

    FOR campo IN
        SELECT * FROM (VALUES
            ('template', 'descricao', 1000),
            ('templatearquivo', 'arquivourl', 1000),
            ('templatenuvem', 'urlacesso', 1000),
            ('imagem', 'url', 500),
            ('imagem', 'descricao', 500)
        ) AS campos(tabela, coluna, limite)
    LOOP
        SELECT data_type, character_maximum_length INTO tipo, tamanho
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = campo.tabela
          AND column_name = campo.coluna;

        IF NOT FOUND OR tipo NOT IN ('character varying', 'text') THEN
            RAISE EXCEPTION 'Coluna %.% ausente ou com tipo inesperado', campo.tabela, campo.coluna;
        END IF;
        IF tipo = 'character varying' AND tamanho IS NOT NULL AND tamanho < campo.limite THEN
            EXECUTE format('ALTER TABLE %I ALTER COLUMN %I TYPE VARCHAR(%s)',
                    campo.tabela, campo.coluna, campo.limite);
        END IF;
    END LOOP;
END
$$;

ALTER TABLE template ALTER COLUMN ativo SET NOT NULL;
