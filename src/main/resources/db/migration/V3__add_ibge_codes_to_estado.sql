BEGIN;

ALTER TABLE estado
    ADD COLUMN IF NOT EXISTS codigo_ibge BIGINT;

UPDATE estado AS e
SET codigo_ibge = referencia.codigo_ibge,
    nome = referencia.nome,
    sigla = referencia.sigla
FROM (VALUES
    ('AC', 12, 'Acre'),
    ('AL', 27, 'Alagoas'),
    ('AM', 13, 'Amazonas'),
    ('AP', 16, U&'Amap\00E1'),
    ('BA', 29, 'Bahia'),
    ('CE', 23, U&'Cear\00E1'),
    ('DF', 53, 'Distrito Federal'),
    ('ES', 32, U&'Esp\00EDrito Santo'),
    ('GO', 52, U&'Goi\00E1s'),
    ('MA', 21, U&'Maranh\00E3o'),
    ('MG', 31, 'Minas Gerais'),
    ('MS', 50, 'Mato Grosso do Sul'),
    ('MT', 51, 'Mato Grosso'),
    ('PA', 15, U&'Par\00E1'),
    ('PB', 25, U&'Para\00EDba'),
    ('PE', 26, 'Pernambuco'),
    ('PI', 22, U&'Piau\00ED'),
    ('PR', 41, U&'Paran\00E1'),
    ('RJ', 33, 'Rio de Janeiro'),
    ('RN', 24, 'Rio Grande do Norte'),
    ('RO', 11, U&'Rond\00F4nia'),
    ('RR', 14, 'Roraima'),
    ('RS', 43, 'Rio Grande do Sul'),
    ('SC', 42, 'Santa Catarina'),
    ('SE', 28, 'Sergipe'),
    ('SP', 35, U&'S\00E3o Paulo'),
    ('TO', 17, 'Tocantins')
) AS referencia(sigla, codigo_ibge, nome)
WHERE upper(btrim(e.sigla)) = referencia.sigla
  AND e.codigo_ibge IS NULL;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM estado WHERE codigo_ibge IS NULL) THEN
        RAISE EXCEPTION 'Nao foi possivel associar um codigo IBGE a todos os estados existentes; confira as siglas em estado';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM estado
        GROUP BY codigo_ibge
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'Ha codigos IBGE duplicados em estado';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM estado
        GROUP BY sigla
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'Ha siglas duplicadas em estado';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM estado
        WHERE nome IS NULL OR btrim(nome) = ''
           OR sigla IS NULL OR btrim(sigla) = ''
    ) THEN
        RAISE EXCEPTION 'Ha estados sem nome ou sigla';
    END IF;
END
$$;

ALTER TABLE estado
    ALTER COLUMN codigo_ibge SET NOT NULL,
    ALTER COLUMN nome SET NOT NULL,
    ALTER COLUMN sigla SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS ux_estado_codigo_ibge
    ON estado (codigo_ibge);

CREATE UNIQUE INDEX IF NOT EXISTS ux_estado_sigla
    ON estado (sigla);

COMMIT;
