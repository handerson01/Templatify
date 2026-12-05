# Templatify

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/templatify-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly JAX-RS)
- SmallRye OpenAPI ([guide](https://quarkus.io/guides/openapi-swaggerui)): Generate OpenAPI schemas and serve Swagger UI for REST API documentation
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Erros da API

Os erros da API são retornados no formato Problem Details do RFC 9457, com o
media type `application/problem+json`. As respostas incluem `type`, `title`,
`status`, `detail` e `instance`; erros de validação também incluem `violations`,
uma lista de objetos com `field` e `message`. Erros inesperados são registrados
no servidor e retornam uma mensagem genérica, sem expor detalhes internos. As
respostas `401` incluem o desafio `WWW-Authenticate: Bearer`.

### Autenticação e autorização

A API usa JWT assinado com RS256. O token identifica a conta e contém os perfis
`ADM`, `CRIADOR` e/ou `CLIENTE`; senhas são armazenadas com hash BCrypt.

#### Credenciais do banco de dados

O usuário e a senha do PostgreSQL são fornecidos pelas variáveis de ambiente
`DB_USERNAME` e `DB_PASSWORD`; não os grave em `application.properties` nem os
envie ao Git. No PowerShell, configure-os na sessão antes de executar a aplicação
ou os testes:

```powershell
$env:DB_USERNAME = "seu-usuario-local"
$env:DB_PASSWORD = "sua-senha-local"
.\mvnw.cmd quarkus:dev
```

Para executar os testes, configure as mesmas variáveis na sessão do PowerShell e
rode `.\mvnw.cmd test`. Os valores deixam de estar disponíveis quando a sessão
termina. Se uma credencial antiga já foi enviada ao Git ou compartilhada, troque-a
no PostgreSQL: removê-la do arquivo não invalida a senha anterior.

#### Primeiro administrador

Não existe cadastro público. No ambiente `dev`, configure `BOOTSTRAP_ADMIN_LOGIN`
e `BOOTSTRAP_ADMIN_PASSWORD` no ambiente do processo antes de iniciar a aplicação.
No perfil `prod`, as mesmas variáveis podem provisionar o primeiro ADM. A conta
inicial só é criada se ainda não existir um ADM; depois do primeiro início, remova
essas variáveis do ambiente. A senha deve ter ao menos 8 caracteres.

#### Cadastro de clientes e criadores

Clientes podem criar a própria conta com `POST /auth/cadastro`:

```json
{
  "login": "cliente1",
  "senha": "uma-senha-forte"
}
```

O servidor sempre atribui o perfil `CLIENTE`; perfis enviados pelo cliente não
são aceitos como fonte de autorização.

Uma pessoa interessada em publicar templates solicita uma conta por
`POST /auth/solicitacoes-criador`:

```json
{
  "nome": "Criador Um",
  "login": "criador1",
  "senha": "uma-senha-forte"
}
```

Essa solicitação cria a conta com perfil `CRIADOR`, vinculada a um novo registro
de criador, mas em estado pendente. Enquanto aguarda, o login com credenciais
válidas retorna `403` com o tipo `urn:templatify:problem:account-pending`; nenhum
JWT é emitido. Um ADM pode consultar as solicitações pendentes com
`GET /auth/solicitacoes-criador` e aprovar uma conta pelo ID de usuário com
`PUT /auth/solicitacoes-criador/{usuarioId}/aprovar`. Essas operações estão
disponíveis somente para ADM e podem ser feitas pelo Swagger. Sem integração de
e-mail, o solicitante descobre que foi aprovado ao tentar entrar novamente.

Contas ADM continuam sendo provisionadas pelo bootstrap ou por um ADM através de
`POST /auth/usuarios`; não existe cadastro público de administrador. O `idAutor`
enviado na criação ou alteração de templates é ignorado por usuários `CRIADOR`:
o servidor usa o criador vinculado à conta autenticada.

#### Login e uso do token

Envie as credenciais para `POST /auth/login`:

```json
{
  "login": "criador1",
  "senha": "uma-senha-forte"
}
```

A resposta inclui um JWT com validade de uma hora. Envie-o nas rotas protegidas:

```http
Authorization: Bearer <token>
```

#### Matriz de acesso

| Rotas | Acesso |
| --- | --- |
| `GET /catalogo/templates` e `GET /catalogo/templates/{id}` | Público; somente templates ativos e campos preparados para a vitrine |
| GET de categorias e formatos | Público; categorias inativas são ocultadas de visitantes |
| GET de gestão em `/templates`, `/templates-arquivo`, `/templates-nuvem` e `/imagens` | ADM consulta todos; CRIADOR consulta apenas os próprios templates/imagens |
| POST, PUT e DELETE de templates e imagens | ADM; CRIADOR somente nos próprios templates |
| GET e alterações em `/categorias` e `/formatos` | Escrita somente ADM; GET público |
| `/precificacoes` | ADM |
| `GET /precificacoes/opcoes` | ADM e CRIADOR; retorna os campos de preço necessários para selecionar uma opção |
| `POST /auth/usuarios` | ADM |

O projeto ainda não possui um indicador de disponibilidade em `Precificacao`;
portanto, `/precificacoes/opcoes` apresenta os registros de preço existentes em
um DTO reduzido. A rota não inclui links de arquivo/nuvem nem checksum. Esses dados
continuam disponíveis somente nas rotas autenticadas de gestão.

#### Chaves JWT

No modo de desenvolvimento/teste, o Quarkus pode usar um par RSA efêmero. Para
produção, configure `JWT_PRIVATE_KEY_LOCATION` e `JWT_PUBLIC_KEY_LOCATION` para
apontarem, respectivamente, à chave privada e à pública. As chaves podem ser
geradas com OpenSSL:

```shell
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out jwt-private.pem
openssl pkey -in jwt-private.pem -pubout -out jwt-public.pem
```

Não versione nem compartilhe `jwt-private.pem`; armazene a chave privada em um
cofre de secrets ou mecanismo seguro de implantação. Tokens incluem emissor
`templatify.unitins.br`, audiência `templatify-api` e expiram após uma hora.

### Precisão dos valores monetários

Os campos `valorBase` e `percentualDesconto` usam `BigDecimal` e aceitam no
máximo duas casas decimais. A API recebe esses valores como números JSON; por
exemplo, `"valorBase": 19.90` e `"percentualDesconto": 12.50`. A busca de
templates por preço também recebe um valor decimal, como
`GET /templates/preco/19.90`.

As respostas de templates na nuvem incluem `valorBase` e `moeda`, além de
`idPrecificacao`, para que o consumidor possa exibir o preço sem buscar a
precificação separadamente.

### Catálogo de templates para a vitrine

Os endpoints de vitrine retornam apenas templates ativos:

- `GET /catalogo/templates` lista os templates.
- `GET /catalogo/templates?nome=canva` filtra pelo nome, sem diferenciar maiúsculas e
  minúsculas.
- `GET /catalogo/templates/{id}` retorna os detalhes do template ou `404` se ele não
  existir ou estiver inativo.

As respostas identificam o tipo como `TEMPLATE`, `NUVEM` ou `ARQUIVO` e incluem
preço, moeda, informações promocionais e imagens. O detalhe também inclui os
dados específicos da plataforma de nuvem ou o tamanho do arquivo. URLs de
acesso/download e checksum não são expostos nesses endpoints.

### Migração de bancos legados

Para bancos existentes, aplique também
`src/main/resources/db/migration/V2__add_account_registration_status.sql`
depois de fazer backup. Ela adiciona o estado das contas, permite o novo perfil
`CLIENTE` e sincroniza a sequência de `Criador`. Exemplo:

```shell
psql -X -v ON_ERROR_STOP=1 -d topicos1db -f src/main/resources/db/migration/V2__add_account_registration_status.sql
```

Para bancos que ainda têm `preco`, `formato` e `imagemurl` diretamente em
`template`, aplique manualmente
`src/main/resources/db/migration/V1__migrate_legacy_template_catalog.sql`
depois de fazer backup. Por exemplo:

```shell
psql -X -v ON_ERROR_STOP=1 -d topicos1db -f src/main/resources/db/migration/V1__migrate_legacy_template_catalog.sql
```

O script preserva as colunas legadas e registros de precificação existentes.
Categorias legadas sem estado definido são marcadas como ativas. Bancos novos,
criados conforme o modelo atual, não precisam dessa migração.

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)

[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
