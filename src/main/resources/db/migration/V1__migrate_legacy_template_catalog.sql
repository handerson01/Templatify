BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'template'
          AND column_name = 'preco'
    ) OR NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'template'
          AND column_name = 'formato'
    ) OR NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'template'
          AND column_name = 'imagemurl'
    ) THEN
        RAISE EXCEPTION 'This migration applies only to the legacy template schema';
    END IF;
END
$$;

ALTER TABLE template ADD COLUMN IF NOT EXISTS id_formato BIGINT;
ALTER TABLE template ADD COLUMN IF NOT EXISTS id_precificacao BIGINT;

UPDATE categoria SET ativa = true WHERE ativa IS NULL;

INSERT INTO formato (nome, extensao)
SELECT v.nome, v.extensao
FROM (VALUES ('Canva', 'canva'), ('Word', 'docx'), ('PowerPoint', 'pptx')) AS v(nome, extensao)
WHERE NOT EXISTS (
    SELECT 1 FROM formato f WHERE lower(btrim(f.nome)) = lower(v.nome)
);

INSERT INTO precificacao (valorbase, moeda, percentualdesconto, iniciopromocao, fimpromocao)
SELECT DISTINCT round(t.preco::numeric, 2), 'BRL', 0,
       NULL::timestamp without time zone, NULL::timestamp without time zone
FROM template t
WHERE t.preco IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM precificacao p
      WHERE p.valorbase = round(t.preco::numeric, 2)
        AND p.moeda = 'BRL'
        AND COALESCE(p.percentualdesconto, 0) = 0
        AND p.iniciopromocao IS NULL
        AND p.fimpromocao IS NULL
  );

UPDATE template AS t
SET id_formato = (
        SELECT MIN(f.id)
        FROM formato f
        WHERE lower(btrim(f.nome)) = lower(btrim(t.formato))
    ),
    id_precificacao = (
        SELECT MIN(p.id)
        FROM precificacao p
        WHERE p.valorbase = round(t.preco::numeric, 2)
          AND p.moeda = 'BRL'
          AND COALESCE(p.percentualdesconto, 0) = 0
          AND p.iniciopromocao IS NULL
          AND p.fimpromocao IS NULL
    )
WHERE t.formato IS NOT NULL
  AND t.preco IS NOT NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM template
        WHERE id_formato IS NULL OR id_precificacao IS NULL
    ) THEN
        RAISE EXCEPTION 'Template rows remain without format or pricing associations';
    END IF;
END
$$;

INSERT INTO imagem (url, descricao, id_template)
SELECT t.imagemurl, NULL, t.id
FROM template t
WHERE t.imagemurl IS NOT NULL
  AND btrim(t.imagemurl) <> ''
  AND NOT EXISTS (
      SELECT 1
      FROM imagem i
      WHERE i.id_template = t.id AND i.url = t.imagemurl
  );

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'template'::regclass
          AND conname = 'fk_template_id_formato'
    ) THEN
        ALTER TABLE template
            ADD CONSTRAINT fk_template_id_formato
            FOREIGN KEY (id_formato) REFERENCES formato(id);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'template'::regclass
          AND conname = 'fk_template_id_precificacao'
    ) THEN
        ALTER TABLE template
            ADD CONSTRAINT fk_template_id_precificacao
            FOREIGN KEY (id_precificacao) REFERENCES precificacao(id);
    END IF;
END
$$;

ALTER TABLE template ALTER COLUMN id_formato SET NOT NULL;
ALTER TABLE template ALTER COLUMN id_precificacao SET NOT NULL;

COMMIT;
