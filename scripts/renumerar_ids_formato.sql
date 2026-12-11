-- Renumera formato.id para 1..N, ordenando por nome (empates por id), e atualiza template.id_formato.
-- Uso manual e pontual: execute primeiro em uma copia, com a aplicacao parada.
-- Nao e uma migracao Flyway. Executa em uma unica transacao e aborta se alguma verificacao falhar.
BEGIN;

LOCK TABLE formato, template IN ACCESS EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM formato WHERE id >= 1000000) THEN
        RAISE EXCEPTION 'Existem formatos com id >= 1000000; revise antes de renumerar';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM pg_constraint c
        WHERE c.contype = 'f'
          AND c.confrelid = 'formato'::regclass
          AND c.conrelid <> 'template'::regclass
    ) THEN
        RAISE EXCEPTION 'Existem outras tabelas referenciando formato; o script precisa ser revisado';
    END IF;
END
$$;

CREATE TEMP TABLE mapa_formato ON COMMIT DROP AS
SELECT id AS id_antigo,
       row_number() OVER (ORDER BY nome, id) AS id_novo,
       nome,
       extensao
FROM formato;

CREATE TEMP TABLE antes_template ON COMMIT DROP AS
SELECT t.id AS id_template, f.nome, f.extensao
FROM template t
JOIN formato f ON f.id = t.id_formato;

-- Passo 1: cria copias com ids temporarios e aponta os templates para elas.
INSERT INTO formato (id, nome, extensao)
SELECT 1000000 + id_novo, nome, extensao FROM mapa_formato;

UPDATE template t
SET id_formato = 1000000 + m.id_novo
FROM mapa_formato m
WHERE t.id_formato = m.id_antigo;

DELETE FROM formato WHERE id < 1000000;

-- Passo 2: cria os ids finais, aponta os templates e remove os temporarios.
INSERT INTO formato (id, nome, extensao)
SELECT id_novo, nome, extensao FROM mapa_formato;

UPDATE template
SET id_formato = id_formato - 1000000
WHERE id_formato >= 1000000;

DELETE FROM formato WHERE id >= 1000000;

SELECT setval(pg_get_serial_sequence('formato', 'id'), (SELECT MAX(id) FROM formato), true);

DO $$
BEGIN
    IF (SELECT count(*) FROM formato) <> (SELECT count(*) FROM mapa_formato)
       OR (SELECT min(id) FROM formato) <> 1
       OR (SELECT max(id) FROM formato) <> (SELECT count(*) FROM formato) THEN
        RAISE EXCEPTION 'Verificacao falhou: ids de formato nao ficaram em 1..N';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM antes_template a
        JOIN template t ON t.id = a.id_template
        JOIN formato f ON f.id = t.id_formato
        WHERE f.nome IS DISTINCT FROM a.nome OR f.extensao IS DISTINCT FROM a.extensao
    ) OR (SELECT count(*) FROM antes_template) <> (SELECT count(*) FROM template WHERE id_formato IS NOT NULL) THEN
        RAISE EXCEPTION 'Verificacao falhou: algum template mudou de formato';
    END IF;
END
$$;

COMMIT;
