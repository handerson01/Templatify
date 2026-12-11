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

### Documentação da API no Swagger

Em desenvolvimento, a documentação interativa fica em
`http://localhost:8080/q/swagger-ui/` e o contrato OpenAPI em
`http://localhost:8080/q/openapi`. Título, grupos, operações, modelos e
descrições de parâmetros são apresentados em português. Os nomes das rotas e
dos campos JSON permanecem inalterados para preservar a compatibilidade da API.

### Logs da camada Resource

Os resources usam `org.jboss.logging.Logger` e os níveis abaixo:

- `DEBUG`: consultas, buscas e quantidades retornadas.
- `INFO`: criações, atualizações, exclusões, login concluído, compras e aprovações.
- `WARN`: tentativas de login rejeitadas, sem registrar login, senha ou corpo da requisição.
- erros inesperados continuam sendo registrados em nível `ERROR` pelo mapper global.

Os logs não registram senhas, JWTs, tokens de recuperação, CPF, e-mail, telefone,
URLs de entrega ou corpos completos de requisição/resposta. Em `dev`,
a categoria `br.unitins.tp1.resource` fica em `DEBUG`; em outros perfis, fica em
`INFO`.

### Diagrama UML do modelo

O diagrama de classes PlantUML das entidades, perfis, heranças e relacionamentos
implementados está em [templatify-modelo.puml](./templatify-modelo.puml).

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
envie ao Git. Copie `.env.example` para `.env` apenas no ambiente local ou use o
cofre de secrets da plataforma de implantação. Em produção, `DB_PASSWORD` deve
ter ao menos 16 caracteres; uma senha mais curta interrompe a inicialização.
No PowerShell, configure as credenciais na sessão antes de executar a aplicação
ou os testes:

```powershell
$env:DB_USERNAME = "seu-usuario-local"
$env:DB_PASSWORD = "sua-senha-local"
.\mvnw.cmd quarkus:dev
```

Para executar testes de integração, configure também `TEST_DB_URL` apontando para
um **banco PostgreSQL dedicado a testes**, nunca para o banco original. Os testes
criam e removem dados:

```powershell
$env:TEST_DB_URL = "jdbc:postgresql://localhost:5432/templatify_testes"
.\mvnw.cmd clean test
```

O usuário e a senha em `DB_USERNAME` e `DB_PASSWORD` precisam ter acesso ao banco
de testes. A primeira execução cria seu esquema com Flyway; os testes de catálogo
também precisam dos dados de exemplo carregados conforme a seção abaixo.
Os valores das variáveis deixam de estar disponíveis quando a sessão termina.
Se uma credencial antiga já foi enviada ao Git ou compartilhada, troque-a no
PostgreSQL: removê-la do arquivo não invalida a senha anterior.

#### Primeiro administrador

Não existe cadastro público de administrador. No ambiente `dev`, o bootstrap
continua opcional: configure `BOOTSTRAP_ADMIN_LOGIN` e
`BOOTSTRAP_ADMIN_PASSWORD` somente quando precisar criar o primeiro ADM. A senha
deve ter ao menos 8 caracteres.

Em `prod`, o bootstrap fica desativado por padrão. Para a primeira implantação,
defina `BOOTSTRAP_ADMIN_ENABLED=true`, além do login e de uma senha com ao menos
12 caracteres. Depois de criar o ADM, defina `BOOTSTRAP_ADMIN_ENABLED=false` e
remova as credenciais do ambiente. Se ele estiver ativado, a falta de qualquer
dado ou uma senha curta impede a inicialização. A conta inicial só é criada
quando ainda não existe um ADM.

Contas claramente identificadas como teste, como `adm-teste`, devem ser
substituídas por uma conta de produção e removidas ou ter a senha rotacionada
antes da publicação. O aplicativo não tenta adivinhar se uma conta já existente
é de teste, portanto essa revisão é uma etapa operacional obrigatória.

#### Cadastro de clientes e criadores

Clientes podem criar a própria conta com `POST /auth/cadastro`:

```json
{
  "login": "cliente1",
  "senha": "uma-senha-forte"
}
```

O servidor sempre atribui o perfil `CLIENTE`; perfis enviados pelo cliente não
são aceitos como fonte de autorização. O cadastro público usa DTOs próprios:
o simples não reutiliza o DTO administrativo nem retorna senha, status ou
`criadorId`; o completo retorna somente os dados pessoais cadastrados e os
perfis.

Também existe o cadastro completo em `POST /auth/cadastro-completo`:

```json
{
  "login": "cliente1",
  "senha": "uma-senha-forte",
  "nome": "Nome Completo",
  "email": "cliente@example.com",
  "telefone": "63999999999",
  "cpf": "52998224725"
}
```

No cadastro completo, nome, e-mail, telefone e CPF são preenchidos na criação.
O CPF aceita 11 dígitos ou o formato `000.000.000-00`, seus dígitos verificadores
são validados e ele é armazenado sem máscara. Login, e-mail e CPF são únicos. O cadastro
continua atribuindo somente o perfil `CLIENTE`. O cadastro simples permanece
disponível para quem deseja completar os dados depois em `PUT /auth/me`.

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

#### Perfil do usuário

Qualquer conta ativa autenticada (`ADM`, `CRIADOR` ou `CLIENTE`) pode consultar
seu próprio perfil com `GET /auth/me` e atualizar nome, e-mail e telefone com
`PUT /auth/me`. O servidor identifica a conta pelo JWT; o corpo não aceita
`usuarioId`, perfis, status, senha ou `criadorId`. O e-mail é normalizado para
minúsculas e deve ser único. Para criadores, o nome público em `Criador.nome`
continua separado do nome pessoal do usuário. Alteração de senha é um fluxo
separado.

Exemplo de `PUT /auth/me`:

```json
{
  "nome": "Nome da Pessoa",
  "email": "pessoa@example.com",
  "telefone": "(63) 99999-9999",
  "cpf": "52998224725"
}
```

#### Alteração e recuperação de senha

Uma conta autenticada pode alterar a senha com `POST /auth/me/senha`, informando
a senha atual e a nova. A nova senha deve ter entre 8 e 72 caracteres. O método
`PUT` antigo continua aceito temporariamente para compatibilidade, mas o Swagger
documenta `POST`, mais adequado à operação de troca de senha.

```json
{
  "senhaAtual": "senha-atual",
  "novaSenha": "senha-nova-forte"
}
```

Para recuperação, `POST /auth/recuperacao-senha` recebe o e-mail cadastrado e
retorna uma resposta genérica. No perfil `dev`, quando o e-mail corresponder a
uma conta ativa, a resposta também inclui `tokenDev`, válido por 15 minutos,
para copiar no Swagger. Esse token é aleatório, de uso único, e somente seu hash
é persistido. Para concluir, envie-o junto com a nova senha a
`POST /auth/recuperacao-senha/confirmar`. Tokens anteriores pendentes são
invalidados quando uma nova solicitação é feita ou a senha é alterada.

Exemplo de confirmação:

```json
{
  "token": "TOKEN_COPIADO_DA_RESPOSTA",
  "novaSenha": "senha-nova-forte"
}
```

O token retornado é uma facilidade **somente de desenvolvimento** e pode revelar
se um e-mail existe; não use esse modo em produção. Como não há envio de e-mail
configurado, o endpoint de solicitação responde `501` fora do perfil `dev`.
Para produção é necessário configurar entrega segura por e-mail. JWTs de login
já emitidos continuam válidos até expirarem (uma hora).

Contas ADM continuam sendo provisionadas pelo bootstrap ou por um ADM através de
`POST /auth/administradores`; não existe cadastro público de administrador. Esse
endpoint recebe somente `login` e `senha`, atribui o perfil `ADM` no servidor e
não aceita `criadorId`. A rota genérica `POST /auth/usuarios` continua disponível
para que um ADM crie contas `CLIENTE` ou `CRIADOR`; ela rejeita `ADM` e informa
qual rota usar. Ao criar perfil `CRIADOR`, envie `criadorId`; esse campo não é
válido para outros perfis. Na criação ou alteração de templates de arquivo e
de nuvem, o `ADM` deve informar em `idAutor` o ID do criador. O `CRIADOR` pode
omitir esse campo: o servidor usa o criador vinculado à conta autenticada e
ignora qualquer `idAutor` enviado.

Exemplo de criação de outra conta administradora:

```json
{
  "login": "novo-administrador",
  "senha": "uma-senha-forte"
}
```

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

#### Endereços de clientes

Na inicialização, o sistema carrega os estados e municípios brasileiros do arquivo
`src/main/resources/localidades-br.csv`, obtido da
[API de Localidades do IBGE](https://servicodados.ibge.gov.br/api/v1/localidades/municipios?orderBy=nome). O
carregamento é idempotente e não apaga nem recria os demais dados do banco.

- `GET /estados` lista estados com ID, nome e sigla.
- `GET /municipios?estadoId={id}` lista os municípios do estado selecionado.
- `POST /enderecos` cadastra um endereço para o cliente do JWT.
- `GET /enderecos` lista os próprios endereços para CLIENTE; ADM lista endereços de
  todas as contas ativas com perfil `CLIENTE`.
- `GET /enderecos/{id}` permite ao CLIENTE consultar somente o próprio endereço;
  ADM pode consultar endereços de qualquer conta ativa com perfil `CLIENTE`.
- `GET /clientes/{clienteId}/enderecos` permite ao ADM listar os endereços de um
  cliente ativo específico. `clienteId` é o ID da conta de usuário.
- `DELETE /enderecos/{id}` permite ao CLIENTE excluir somente um endereço seu;
  endereços de terceiros retornam `404`.

Os endpoints de municípios e os listados abaixo usam o contrato de paginação
descrito na seção "Paginação da API". `GET /estados` continua retornando a lista
simples, pois há somente 27 estados.

Os dois primeiros endpoints são públicos, pois servem para preencher os seletores
de localização. O cadastro de endereço exige perfil `CLIENTE`; as consultas exigem
perfil `CLIENTE` ou `ADM`, conforme descrito acima. As respostas incluem `idCliente`
para identificar o proprietário. O corpo do cadastro recebe os dados postais e
`idMunicipio`; não recebe `clienteId` nem `estadoId`, pois o cliente vem do JWT e o
estado vem da relação do município.
Exemplo:

```json
{
  "logradouro": "Rua das Flores",
  "numero": "123",
  "complemento": "Apto 4",
  "bairro": "Centro",
  "cep": "77000-000",
  "idMunicipio": 10
}
```

#### Compras de templates

`POST /compras` exige token `CLIENTE` e recebe os IDs dos templates ativos:

```json
{
  "idsTemplates": [1, 4]
}
```

O comprador é identificado pelo JWT. O servidor consulta os preços atuais,
aplica uma promoção vigente quando houver e calcula o total; valores enviados
pelo cliente não são aceitos. O corpo não recebe `clienteId`, preço nem total.
O pagamento é simulado: a compra é criada como
`CONFIRMADA`, sem integração com provedor externo. Itens guardam o nome e o preço
praticado no momento da compra para preservar o histórico.
Templates que já aparecem em compras não podem ser excluídos; podem ser inativados
para deixar de aparecer no catálogo sem apagar o histórico.
As respostas de compra e histórico incluem `urlEntrega` somente para o comprador
autenticado: para templates de arquivo, é a URL do arquivo; para templates na
nuvem, é a URL de acesso e os dados da plataforma. O catálogo público continua sem
expor esses links.

- `GET /compras` lista o histórico do cliente autenticado.
- `GET /compras/{id}` consulta uma compra pelo ID somente se pertencer ao cliente autenticado.
- `GET /administracao/compras` permite ao ADM consultar todas as compras, com paginação
  (`pagina` e `tamanho`) e identificação do cliente comprador.

#### Lista de desejos

A lista é persistida por conta e todas as operações exigem JWT com perfil
`CLIENTE`. O proprietário é sempre identificado pelo token:

- `GET /lista-desejos` lista os templates desejados pelo cliente autenticado.
- `PUT /lista-desejos/{templateId}` adiciona um template ativo; a operação é
  idempotente e repetir a chamada não cria uma entrada duplicada.
- `DELETE /lista-desejos/{templateId}` remove o template da lista do cliente.

As respostas não incluem URLs de entrega. Se um template for inativado, permanece
na lista e aparece com `templateDisponivel: false`; se for excluído antes de ser
comprado, sua entrada é removida da lista.

#### Paginação da API

As listagens de maior volume aceitam `pagina` e `tamanho`:

```http
GET /catalogo/templates?pagina=0&tamanho=20
```

- `pagina` começa em zero e tem valor padrão `0`;
- `tamanho` tem padrão `20`, mínimo `1` e máximo `100`;
- a ordenação é fixa e estável por ID ou pela ordenação de negócio do endpoint;
- um valor inválido retorna `400` em Problem Details;
- a filtragem de usuário ocorre antes da paginação no banco.

Por compatibilidade com clientes existentes, os nomes antigos `page` e `size`
continuam aceitos, mas não são exibidos na documentação Swagger.

As respostas paginadas têm este formato:

```json
{
  "conteudo": [],
  "pagina": 0,
  "tamanho": 20,
  "totalElementos": 100,
  "totalPaginas": 5,
  "primeira": true,
  "ultima": false
}
```

São paginados o catálogo, buscas de gestão de templates, templates de arquivo e
nuvem, imagens, municípios, histórico de compras, lista de desejos, clientes,
endereços e solicitações pendentes de criador. Categorias, formatos, estados e
precificações continuam como listas simples por terem cardinalidade reduzida.
Uma página válida depois da última retorna `conteudo: []` com os totais
mantidos. O frontend deve consumir `conteudo` em vez de tratar a resposta como
um array direto.

#### Matriz de acesso

| Rotas | Acesso |
| --- | --- |
| `GET /catalogo/templates` e `GET /catalogo/templates/{id}` | Público; somente templates ativos e campos preparados para a vitrine |
| GET de categorias e formatos | Público; categorias inativas são ocultadas de visitantes |
| `GET /estados` e `GET /municipios?estadoId={id}` | Público; opções para seleção de endereço |
| `GET /enderecos` e `GET /enderecos/{id}` | CLIENTE (somente os próprios endereços) e ADM (endereços de clientes ativos) |
| `GET /clientes/{clienteId}/enderecos` | ADM; endereços do cliente ativo informado |
| `GET /clientes` | ADM; lista contas com perfil CLIENTE sem expor senha |
| `POST /enderecos` | CLIENTE; o proprietário é identificado pelo JWT |
| `DELETE /enderecos/{id}` | CLIENTE; somente o proprietário identificado pelo JWT |
| `POST /compras`, `GET /compras` e `GET /compras/{id}` | CLIENTE; o comprador e o histórico são limitados pelo JWT |
| `GET /administracao/compras` | ADM; histórico geral paginado, com identificador e login do cliente |
| `GET /lista-desejos`, `PUT /lista-desejos/{templateId}` e `DELETE /lista-desejos/{templateId}` | CLIENTE; lista própria, vinculada ao JWT |
| `GET /auth/me` e `PUT /auth/me` | ADM, CRIADOR ou CLIENTE; somente o próprio perfil |
| `POST /auth/cadastro` e `POST /auth/cadastro-completo` | Público; ambos criam somente CLIENTE |
| `POST /auth/me/senha` | ADM, CRIADOR ou CLIENTE; exige a senha atual e JWT válido |
| `POST /auth/recuperacao-senha` e `POST /auth/recuperacao-senha/confirmar` | Públicos; recuperação por token de uso único, token visível apenas em dev |
| GET de gestão em `/templates`, `/templates-arquivo`, `/templates-nuvem` e `/imagens` | ADM consulta todos; CRIADOR consulta apenas os próprios templates/imagens |
| POST, PUT e DELETE de templates e imagens | ADM; CRIADOR somente nos próprios templates |
| GET e alterações em `/categorias` e `/formatos` | Escrita somente ADM; GET público |
| `GET /precificacoes` | ADM e CRIADOR |
| `POST`, `PUT`, `DELETE` e `GET /precificacoes/{id}` | ADM |
| `POST /auth/usuarios` | ADM; cria contas CLIENTE ou CRIADOR, nunca ADM |
| `POST /auth/administradores` | ADM; cria exclusivamente perfil ADM |

#### Semântica dos métodos HTTP

- `GET` é usado para consulta, sem alterar recursos.
- `POST` é usado para criar recursos e para operações de comando, como login,
  compra e troca de senha. `POST /auth/me/senha` é o método documentado; o
  `PUT` antigo continua aceito temporariamente para compatibilidade.
- `PUT` substitui a representação editável do recurso. Em
  `PUT /templates-arquivo/{id}` e `PUT /templates-nuvem/{id}`, envie `ativo`
  explicitamente; esse campo continua opcional na criação, quando assume `true`.
- A aprovação de uma solicitação de criador é repetível: se a conta já estiver
  ativa como criador, repetir o `PUT` retorna o estado atual sem alterar dados.
- `DELETE` responde sem conteúdo quando conclui a exclusão. Recursos vinculados
  ou já comprados não podem ser removidos e retornam conflito `409`.
- A API ainda não expõe `PATCH`; as atualizações atuais usam `PUT` com a
  representação completa. `POST` de criação retorna `201 Created` e inclui
  `Location` quando existe uma rota de consulta do recurso pelo ID.

O projeto ainda não possui um indicador de disponibilidade em `Precificacao`;
por isso, a listagem apresenta todos os registros de preço existentes.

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

O perfil `prod` exige as duas localizações, não aceita a mesma localização para
chave privada e pública e falha ao iniciar se as variáveis estiverem ausentes ou
vazias. Mantenha a chave privada fora do repositório e prefira um segredo montado
pelo ambiente de execução, em vez de colocá-la dentro da imagem.

#### CORS e cabeçalhos de segurança

Em produção, `CORS_ALLOWED_ORIGINS` é obrigatório e deve conter somente origens
HTTPS exatas, separadas por vírgulas e sem caminho:

```powershell
$env:CORS_ALLOWED_ORIGINS = "https://app.templatify.com,https://admin.templatify.com"
```

Origens HTTP, curinga `*`, caminhos e configurações vazias são recusadas na
inicialização. Desenvolvimento permite, por padrão, apenas os endereços locais
mais comuns nas portas 3000, 4200 e 5173; esse padrão pode ser sobrescrito com
`CORS_ALLOWED_ORIGINS`.

O CORS não concede autenticação: ele limita quais sites podem chamar a API pelo
navegador. Os endpoints continuam usando JWT e as regras por perfil
`ADM`/`CRIADOR`/`CLIENTE`. As respostas recebem `X-Content-Type-Options`,
`X-Frame-Options` e `Referrer-Policy`; em `prod`, também é enviado HSTS e
`X-Frame-Options` passa a `DENY`. Em desenvolvimento, `SAMEORIGIN` permite que
a própria Dev UI incorpore o Swagger. Use HTTPS antes do aplicativo, inclusive
quando houver um proxy reverso.

#### Checklist mínimo de produção

1. Use um `DB_PASSWORD` exclusivo, com 16 caracteres ou mais, rotacionando
   senhas usadas fora do cofre.
2. Configure `JWT_PRIVATE_KEY_LOCATION` e `JWT_PUBLIC_KEY_LOCATION` com um par
   RSA persistente.
3. Configure `CORS_ALLOWED_ORIGINS` apenas com os frontends HTTPS publicados.
4. Deixe `BOOTSTRAP_ADMIN_ENABLED=false`; ative-o somente durante a criação do
   primeiro ADM e remova as credenciais depois.
5. Revise contas administrativas existentes e remova ou rotacione contas de teste.
6. Execute a implantação atrás de HTTPS e faça backup/restauração testada antes
   de aplicar migrações.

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
acesso/download não são expostas nesses endpoints.

Nas respostas de gestão de templates de arquivo e nos detalhes do catálogo,
`tamanhoBytes` mantém o tamanho exato; `tamanhoMb` é calculado para exibição em
megabytes decimais (1 MB = 1.000.000 bytes), arredondado para duas casas decimais.

O tamanho aceito para templates de arquivo é configurado por
`TEMPLATIFY_MAX_TEMPLATE_FILE_SIZE_BYTES`, com padrão de 209.715.200 bytes
(200 MiB). Um valor acima do limite retorna `413 Payload Too Large`. O corpo JSON
da API também é limitado a 1 MiB.

No modelo atual, o template em si é hospedado externamente: a API recebe a URL,
o tamanho declarado, e não armazena o binário no PostgreSQL. O
limite de 200 MiB protege o cadastro desses metadados, mas o armazenamento deve
medir novamente o arquivo real durante o upload. Uma futura rota multipart deve
usar streaming, calcular o checksum no servidor e enviar o arquivo a um
armazenamento externo/CDN; não deve carregar o conteúdo completo em memória.

### Esquema PostgreSQL e Flyway

O PostgreSQL continua sendo o banco usado pela aplicação. O Flyway aplica as
migrações em `src/main/resources/db/flyway` ao iniciar; o Hibernate apenas valida
<<<<<<< HEAD
o esquema. No perfil `dev`, a aplicação carrega `import.sql` automaticamente
quando o catálogo está vazio. Em produção e nos testes, o carregamento não é
automático.
=======
o esquema. A aplicação não executa mais `import.sql` automaticamente.
>>>>>>> b5d8d23b319a3a25a8cf12ad1ca5f61d18974224
Nunca edite uma migração já aplicada: crie uma nova versão.

A V4 remove a coluna `templatearquivo.checksum` e seus valores existentes.
Faça backup antes de atualizar um banco que contenha esses dados.

O índice de CPF da V1 segue a regra do banco legado: exige unicidade apenas
quando o CPF não é nulo nem vazio. As validações da API continuam em vigor.

`DB_URL` permite escolher o banco da aplicação e, se omitida, continua apontando
para `jdbc:postgresql://localhost:5432/topicos1db`. Para testes, use
`TEST_DB_URL`, que não possui valor padrão.

**Banco novo:** crie um banco PostgreSQL vazio e configure `DB_URL` para ele antes
de iniciar a aplicação. O Flyway cria o esquema e o bootstrap carrega localidades.
<<<<<<< HEAD
Ao iniciar com `.\mvnw.cmd quarkus:dev`, os exemplos de catálogo também são
carregados. Se qualquer tabela de catálogo já contiver dados, a importação é
ignorada para preservar os registros existentes; a aplicação informa isso no log.
Os exemplos não criam contas de usuário: para o primeiro administrador, siga a
seção **Primeiro administrador**. Use um banco dedicado ao desenvolvimento.

Para adicionar exemplos manualmente a um banco vazio dedicado a testes, após a
criação do esquema, execute no PowerShell a partir da raiz:
=======
Nenhum template de exemplo é inserido automaticamente em qualquer ambiente.

Para adicionar exemplos **somente a um banco novo e dedicado a desenvolvimento ou
testes**, após a criação do esquema, execute no PowerShell a partir da raiz:
>>>>>>> b5d8d23b319a3a25a8cf12ad1ca5f61d18974224

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -p 5432 `
  -U seu-usuario -d nome_do_banco_de_teste -W -X -v ON_ERROR_STOP=1 `
  -f "src\main\resources\import.sql"
```

O script só funciona com catálogo vazio e executa em uma transação. Não o execute
em bancos existentes ou de produção.

**Banco existente sem Flyway:** não habilite o baseline automaticamente em todos
os ambientes. Faça backup e teste a restauração; depois, trabalhe primeiro em uma
cópia. A V1 descreve o esquema atual, não executa as migrações legadas antigas:
confira se todas já foram aplicadas e se o esquema, os índices e as restrições da
cópia correspondem à V1. A verificação `beforeBaseline.sql` confere colunas,
índice de e-mail e status nulos, mas não garante sozinha toda essa equivalência.
Se houver `template.ativo` nulo, decida seu valor antes da migração; ela não os
altera automaticamente.

Somente depois dessas verificações, configure as credenciais e `DB_URL` para a
**cópia**, confirme o nome do banco e faça uma inicialização pontual com baseline
na versão 1:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/templatify_teste_backup"
.\mvnw.cmd quarkus:dev "-Dquarkus.flyway.baseline-on-migrate=true" "-Dquarkus.flyway.baseline-version=1"
```

Esse comando escreve no banco escolhido: registra o baseline e aplica as
migrações posteriores. Confira o histórico
em `flyway_schema_history`, os dados e os fluxos da aplicação. Depois, pare a
aplicação e inicie normalmente **sem** os parâmetros de baseline. Planeje a
aplicação no banco original somente depois que os testes na cópia forem aprovados,
com backup atualizado. Nunca use baseline para esconder migrações não aplicadas.

Os scripts em `src/main/resources/db/migration` são **históricos e manuais**;
não fazem parte das migrações automáticas do Flyway. Os procedimentos seguintes
se aplicam apenas a bancos antigos ainda não atualizados e devem ser avaliados em
uma cópia antes do baseline.

#### Limpeza segura das estruturas legadas

A V3 investiga e remove somente colunas duplicadas que não são usadas pela
aplicação atual:

- `template.formato`, `template.preco` e `template.imagemurl`, somente quando
  todos os valores preenchidos correspondem a `id_formato`, `id_precificacao` e
  à tabela `imagem`, respectivamente;
- `estado.datacriacao` e `estado.dataatualizacao`, somente quando estiverem
  vazios.

Qualquer divergência, registro ou referência inesperada interrompe a migração e
desfaz toda a limpeza, em vez de apagar dados. As tabelas `usuario` e
`usuario_perfil` não são alteradas. Elas são mantidas separadas das tabelas
atuais `templatify_usuario` e `templatify_usuario_perfil`, usadas pela entidade
`Usuario`. O campo `estado.idregiao` também é mantido, mesmo sem uso atual,
porque contém dados sem substituto equivalente no modelo.
`templatenuvem.plataforma` não é legado: ele é usado pela API para identificar
a plataforma dos templates em nuvem.

### Migração manual de bancos legados

Para bancos existentes, aplique também
`src/main/resources/db/migration/V2__add_account_registration_status.sql`
depois de fazer backup. Ela adiciona o estado das contas, permite o novo perfil
`CLIENTE` e sincroniza a sequência de `Criador`. Exemplo:

```shell
psql -X -v ON_ERROR_STOP=1 -d topicos1db -f src/main/resources/db/migration/V2__add_account_registration_status.sql
```

Se o banco já possui as tabelas `estado` e `municipio` de um esquema anterior,
aplique, após backup, `src/main/resources/db/migration/V3__add_ibge_codes_to_estado.sql`
antes de iniciar a aplicação com o novo carregamento de localidades. A migração
associa os códigos IBGE às siglas dos estados existentes sem remover registros;
na próxima inicialização, o bootstrap cadastra os estados e municípios que faltam.
No Windows com PostgreSQL 18, execute a partir da raiz do projeto:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -p 5432 -U topicos1 -d topicos1db -W -X -v ON_ERROR_STOP=1 -f "src\main\resources\db\migration\V3__add_ibge_codes_to_estado.sql"
```

Para bancos que já possuem `templatify_usuario`, aplique também
`src/main/resources/db/migration/V4__add_user_profile_fields.sql` após backup.
Ela adiciona nome, e-mail e telefone como campos opcionais para preservar contas
existentes e cria um índice que impede e-mails duplicados, ignorando maiúsculas e
minúsculas. No Windows com PostgreSQL 18, execute a partir da raiz do projeto:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -p 5432 -U topicos1 -d topicos1db -W -X -v ON_ERROR_STOP=1 -f "src\main\resources\db\migration\V4__add_user_profile_fields.sql"
```

Para bancos existentes, aplique também
`src/main/resources/db/migration/V5__create_password_reset_token.sql` após backup.
Ela cria a tabela de tokens de recuperação de senha:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -p 5432 -U topicos1 -d topicos1db -W -X -v ON_ERROR_STOP=1 -f "src\main\resources\db\migration\V5__create_password_reset_token.sql"
```

Para bancos existentes, aplique também
`src/main/resources/db/migration/V6__add_cpf_to_user.sql` após backup. Ela adiciona
o CPF opcional para contas antigas e cria o índice de unicidade:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -p 5432 -U topicos1 -d topicos1db -W -X -v ON_ERROR_STOP=1 -f "src\main\resources\db\migration\V6__add_cpf_to_user.sql"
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

### Renumeração dos IDs de formato (opcional)

`scripts/renumerar_ids_formato.sql` renumera `formato.id` para 1..N (ordem
alfabética) e atualiza `template.id_formato`, em uma única transação com
verificações. É um script manual, não uma migração Flyway: faça backup, pare a
aplicação, teste primeiro em uma cópia e saiba que clientes que guardem IDs de
formato fixos podem quebrar.

```powershell
psql -v ON_ERROR_STOP=1 -f scripts\renumerar_ids_formato.sql
```

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)

[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
