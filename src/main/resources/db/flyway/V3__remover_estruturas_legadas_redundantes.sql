DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'template'
          AND column_name = 'formato'
    ) THEN
        IF EXISTS (
            SELECT 1
            FROM template t
            LEFT JOIN formato f ON f.id = t.id_formato
            WHERE t.formato IS NOT NULL
              AND btrim(t.formato) <> ''
              AND lower(btrim(t.formato)) IS DISTINCT FROM lower(btrim(f.nome))
        ) THEN
            RAISE EXCEPTION 'template.formato contem valor que nao corresponde a id_formato';
        END IF;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'template'
          AND column_name = 'preco'
    ) THEN
        IF EXISTS (
            SELECT 1
            FROM template t
            LEFT JOIN precificacao p ON p.id = t.id_precificacao
            WHERE t.preco IS NOT NULL
              AND round(t.preco::numeric, 2) IS DISTINCT FROM p.valorbase
        ) THEN
            RAISE EXCEPTION 'template.preco contem valor que nao corresponde a id_precificacao';
        END IF;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'template'
          AND column_name = 'imagemurl'
    ) THEN
        IF EXISTS (
            SELECT 1
            FROM template t
            WHERE t.imagemurl IS NOT NULL
              AND btrim(t.imagemurl) <> ''
              AND NOT EXISTS (
                  SELECT 1
                  FROM imagem i
                  WHERE i.id_template = t.id
                    AND i.url = t.imagemurl
              )
        ) THEN
            RAISE EXCEPTION 'template.imagemurl contem URL ausente da tabela imagem';
        END IF;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'estado'
          AND column_name = 'datacriacao'
    ) THEN
        IF EXISTS (SELECT 1 FROM estado WHERE datacriacao IS NOT NULL) THEN
            RAISE EXCEPTION 'estado.datacriacao contem registros e exige migracao';
        END IF;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'estado'
          AND column_name = 'dataatualizacao'
    ) THEN
        IF EXISTS (SELECT 1 FROM estado WHERE dataatualizacao IS NOT NULL) THEN
            RAISE EXCEPTION 'estado.dataatualizacao contem registros e exige migracao';
        END IF;
    END IF;
END
$$;

ALTER TABLE template
    DROP COLUMN IF EXISTS preco,
    DROP COLUMN IF EXISTS formato,
    DROP COLUMN IF EXISTS imagemurl;

ALTER TABLE estado
    DROP COLUMN IF EXISTS datacriacao,
    DROP COLUMN IF EXISTS dataatualizacao;
