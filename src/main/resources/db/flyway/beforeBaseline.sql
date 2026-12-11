DO $$
DECLARE
    campo RECORD;
BEGIN
    FOR campo IN
        SELECT * FROM (VALUES
            ('categoria', 'id'), ('categoria', 'nome'), ('categoria', 'descricao'), ('categoria', 'ativa'),
            ('criador', 'id'), ('criador', 'nome'),
            ('formato', 'id'), ('formato', 'nome'), ('formato', 'extensao'),
            ('precificacao', 'id'), ('precificacao', 'valorbase'), ('precificacao', 'moeda'),
            ('precificacao', 'percentualdesconto'), ('precificacao', 'iniciopromocao'), ('precificacao', 'fimpromocao'),
            ('templatify_usuario', 'id'), ('templatify_usuario', 'login'), ('templatify_usuario', 'senha'),
            ('templatify_usuario', 'nome'), ('templatify_usuario', 'email'), ('templatify_usuario', 'telefone'),
            ('templatify_usuario', 'cpf'), ('templatify_usuario', 'status'), ('templatify_usuario', 'id_criador'),
            ('templatify_usuario_perfil', 'id_usuario'), ('templatify_usuario_perfil', 'perfil'),
            ('estado', 'id'), ('estado', 'codigo_ibge'), ('estado', 'nome'), ('estado', 'sigla'),
            ('municipio', 'id'), ('municipio', 'codigo_ibge'), ('municipio', 'nome'), ('municipio', 'id_estado'),
            ('endereco', 'id'), ('endereco', 'logradouro'), ('endereco', 'numero'), ('endereco', 'complemento'),
            ('endereco', 'bairro'), ('endereco', 'cep'), ('endereco', 'id_municipio'), ('endereco', 'id_usuario'),
            ('template', 'id'), ('template', 'nome'), ('template', 'descricao'), ('template', 'ativo'),
            ('template', 'id_categoria'), ('template', 'id_autor'), ('template', 'id_formato'),
            ('template', 'id_precificacao'),
            ('templatearquivo', 'id'), ('templatearquivo', 'arquivourl'),
            ('templatearquivo', 'tamanhobytes'), ('templatearquivo', 'checksum'),
            ('templatenuvem', 'id'), ('templatenuvem', 'urlacesso'),
            ('templatenuvem', 'plataforma'), ('templatenuvem', 'requercontapaga'),
            ('imagem', 'id'), ('imagem', 'url'), ('imagem', 'descricao'), ('imagem', 'id_template'),
            ('compra', 'id'), ('compra', 'id_cliente'), ('compra', 'data_compra'), ('compra', 'status'),
            ('compra', 'valor_total'), ('compra', 'moeda'),
            ('itemcompra', 'id'), ('itemcompra', 'id_compra'), ('itemcompra', 'id_template'),
            ('itemcompra', 'nome_template'), ('itemcompra', 'valor_unitario'),
            ('item_lista_desejo', 'id'), ('item_lista_desejo', 'id_usuario'),
            ('item_lista_desejo', 'id_template'), ('item_lista_desejo', 'adicionado_em'),
            ('token_recuperacao_senha', 'id'), ('token_recuperacao_senha', 'id_usuario'),
            ('token_recuperacao_senha', 'token_hash'), ('token_recuperacao_senha', 'criado_em'),
            ('token_recuperacao_senha', 'expira_em'), ('token_recuperacao_senha', 'usado_em')
        ) AS campos(tabela, coluna)
    LOOP
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = current_schema()
              AND table_name = campo.tabela AND column_name = campo.coluna
        ) THEN
            RAISE EXCEPTION 'Baseline recusado: coluna %.% ausente', campo.tabela, campo.coluna;
        END IF;
    END LOOP;

    IF NOT EXISTS (
        SELECT 1 FROM pg_indexes
        WHERE schemaname = current_schema()
          AND tablename = 'templatify_usuario'
          AND indexname = 'ux_templatify_usuario_email_lower'
          AND indexdef LIKE 'CREATE UNIQUE INDEX%'
    ) THEN
        RAISE EXCEPTION 'Baseline recusado: indice unico de e-mail ausente';
    END IF;

    IF EXISTS (SELECT 1 FROM template WHERE ativo IS NULL) THEN
        RAISE EXCEPTION 'Baseline recusado: existem templates sem status';
    END IF;
END
$$;
