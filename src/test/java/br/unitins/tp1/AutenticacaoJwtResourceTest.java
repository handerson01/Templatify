package br.unitins.tp1;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.is;

import java.util.Set;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CriarUsuarioDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.CriadorRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@QuarkusTest
class AutenticacaoJwtResourceTest extends AuthenticatedQuarkusTest {

    @Inject
    UsuarioService usuarioService;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    CriadorRepository criadorRepository;

    private final List<Long> usuariosCriadosIds = new ArrayList<>();
    private final List<Long> criadoresCriadosIds = new ArrayList<>();
    private final List<Long> imagensCriadasIds = new ArrayList<>();

    @AfterEach
    @Transactional
    void removerUsuarioDeTeste() {
        usarToken(tokenParaAdmin());
        imagensCriadasIds.forEach(id -> given().when().delete("/imagens/{id}", id)
                .then().statusCode(anyOf(is(204), is(404))));
        usuariosCriadosIds.forEach(usuarioRepository::deleteById);
        criadoresCriadosIds.forEach(criadorRepository::deleteById);
        usarToken(tokenParaAdmin());
    }

    @Test
    void loginEmiteTokenQueAutorizaPerfilDoUsuario() {
        String login = "admin-" + UUID.randomUUID();
        Usuario usuario = usuarioService.criar(new CriarUsuarioDTO(
                login, "senha-segura-123", Set.of(Perfil.ADM), null));
        usuariosCriadosIds.add(usuario.getId());

        String token = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123"}
                        """.formatted(login))
                .when().post("/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("login", equalTo(login))
                .body("perfis[0]", equalTo("ADM"))
                .extract().path("token");

        given()
                .header("Authorization", "Bearer " + token)
                .when().get("/precificacoes")
                .then().statusCode(200);

        given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-incorreta"}
                        """.formatted(login))
                .when().post("/auth/login")
                .then()
                .statusCode(401)
                .contentType("application/problem+json")
                .header("WWW-Authenticate", equalTo("Bearer"))
                .body("type", equalTo("urn:templatify:problem:unauthorized"))
                .body("status", equalTo(401));

        given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123","perfis":["ADM"]}
                        """.formatted(login))
                .when().post("/auth/usuarios")
                .then()
                .statusCode(409)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:conflict"))
                .body("status", equalTo(409));
    }

    @Test
    void clientePodeSeCadastrarMasNaoEscolherOutroPerfil() {
        String login = "cliente-" + UUID.randomUUID();
        Number usuarioId = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123","perfis":["ADM"]}
                        """.formatted(login))
                .when().post("/auth/cadastro")
                .then()
                .statusCode(201)
                .body("login", equalTo(login))
                .body("perfis[0]", equalTo("CLIENTE"))
                .extract().path("usuarioId");
        usuariosCriadosIds.add(usuarioId.longValue());

        String token = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123"}
                        """.formatted(login))
                .when().post("/auth/login")
                .then()
                .statusCode(200)
                .body("perfis[0]", equalTo("CLIENTE"))
                .extract().path("token");

        usarToken(token);
        given().when().get("/precificacoes")
                .then()
                .statusCode(403)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:forbidden"));

        given()
                .contentType("application/json")
                .body("""
                        {"login":"nao-pode-criar-adm","senha":"senha-segura-123","perfis":["ADM"]}
                        """)
                .when().post("/auth/usuarios")
                .then().statusCode(403);
    }

    @Test
    void solicitacaoCriadorFicaPendenteAteAprovacaoDoAdm() {
        String login = "solicitante-" + UUID.randomUUID();
        Number usuarioId = given()
                .contentType("application/json")
                .body("""
                        {"nome":"Criador de Teste","login":"%s","senha":"senha-segura-123"}
                        """.formatted(login))
                .when().post("/auth/solicitacoes-criador")
                .then()
                .statusCode(201)
                .body("login", equalTo(login))
                .body("nome", equalTo("Criador de Teste"))
                .body("status", equalTo("PENDENTE"))
                .body("$", not(hasKey("senha")))
                .extract().path("usuarioId");
        usuariosCriadosIds.add(usuarioId.longValue());
        criadoresCriadosIds.add(usuarioRepository.findById(usuarioId.longValue()).getCriador().getId());

        given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-errada"}
                        """.formatted(login))
                .when().post("/auth/login")
                .then().statusCode(401)
                .body("type", equalTo("urn:templatify:problem:unauthorized"));

        given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123"}
                        """.formatted(login))
                .when().post("/auth/login")
                .then()
                .statusCode(403)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:account-pending"))
                .body("detail", equalTo("Sua conta precisa ser aprovada pelo administrador."));

        usarToken(tokenParaCriador(1L));
        given().when().get("/auth/solicitacoes-criador")
                .then().statusCode(403);
        given().when().put("/auth/solicitacoes-criador/{usuarioId}/aprovar", usuarioId)
                .then().statusCode(403);

        usarToken(tokenParaAdmin());
        given().when().get("/auth/solicitacoes-criador")
                .then()
                .statusCode(200)
                .body("usuarioId", hasItem(usuarioId.intValue()))
                .body("find { it.usuarioId == %d }.status".formatted(usuarioId.intValue()),
                        equalTo("PENDENTE"))
                .body("find { it.usuarioId == %d }".formatted(usuarioId.intValue()),
                        not(hasKey("senha")));

        given().when().put("/auth/solicitacoes-criador/{usuarioId}/aprovar", usuarioId)
                .then()
                .statusCode(200)
                .body("status", equalTo("ATIVA"));

        String tokenCriador = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123"}
                        """.formatted(login))
                .when().post("/auth/login")
                .then()
                .statusCode(200)
                .body("perfis[0]", equalTo("CRIADOR"))
                .extract().path("token");

        given()
                .header("Authorization", "Bearer " + tokenCriador)
                .when().get("/precificacoes/opcoes")
                .then().statusCode(200);
    }

    @Test
    void rotaDeOpcoesExigeAutenticacaoEPermiteCriadorSemExporAdministracao() {
        usarToken(tokenParaCriador(1L));

        given().when().get("/precificacoes/opcoes")
                .then()
                .statusCode(200)
                .body("[0]", hasKey("id"))
                .body("[0]", not(hasKey("arquivoUrl")));

        given().when().get("/precificacoes")
                .then()
                .statusCode(403)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:forbidden"))
                .body("status", equalTo(403));

        given()
                .contentType("application/json")
                .body("""
                        {"login":"nao-autorizado","senha":"senha-segura-123","perfis":["ADM"]}
                        """)
                .when().post("/auth/usuarios")
                .then()
                .statusCode(403)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:forbidden"))
                .body("status", equalTo(403));

        removerTokenPadrao();
        given().when().get("/catalogo/templates")
                .then().statusCode(200);
        given().when().get("/categorias")
                .then().statusCode(200);
        given().when().get("/formatos")
                .then().statusCode(200);

        given().when().get("/precificacoes/opcoes")
                .then()
                .statusCode(401)
                .contentType("application/problem+json")
                .header("WWW-Authenticate", equalTo("Bearer"))
                .body("type", equalTo("urn:templatify:problem:unauthorized"))
                .body("status", equalTo(401));
    }

    @Test
    void criadorSoGerenciaTemplatesVinculadosAoSeuId() {
        long formatoId = TemplateCatalogTestData.formatoId("Canva");
        long precificacaoId = TemplateCatalogTestData.precificacaoId("29.90");
        long criadorId = criadorRepository.listAll().stream()
                .map(criador -> criador.getId())
                .filter(id -> usuarioRepository.count("criador.id", id) == 0)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Não há criador sem conta para o teste."));
        String criadorLogin = "criador-" + UUID.randomUUID();
        Number usuarioId = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123","perfis":["CRIADOR"],"criadorId":%d}
                        """.formatted(criadorLogin, criadorId))
                .when().post("/auth/usuarios")
                .then().statusCode(201)
                .body("criadorId", equalTo((int) criadorId))
                .extract().path("usuarioId");
        usuariosCriadosIds.add(usuarioId.longValue());

        String tokenCriador = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-segura-123"}
                        """.formatted(criadorLogin))
                .when().post("/auth/login")
                .then().statusCode(200)
                .extract().path("token");

        String ownedName = "owner-" + UUID.randomUUID();
        Number templateIdResponse = given()
                .contentType("application/json")
                .body(templateJson(ownedName, criadorId, formatoId, precificacaoId))
                .when().post("/templates-nuvem")
                .then().statusCode(201)
                .extract().path("id");
        long templateId = templateIdResponse.longValue();

        usarToken(tokenCriador);
        given().when().get("/templates-nuvem/{id}", templateId)
                .then().statusCode(200);
        given().when().get("/templates-nuvem")
                .then().statusCode(200)
                .body("id", hasItem((int) templateId));

        Number createdAsCreatorResponse = given()
                .contentType("application/json")
                .body(templateJson("creator-" + UUID.randomUUID(), 999999L, formatoId, precificacaoId))
                .when().post("/templates-nuvem")
                .then().statusCode(201)
                .body("idAutor", equalTo((int) criadorId))
                .extract().path("id");
        long createdAsCreatorId = createdAsCreatorResponse.longValue();

        Number imagemResponse = given()
                .contentType("application/json")
                .body("""
                        {"url":"https://example.com/preview.png","descricao":"preview","idTemplate":%d}
                        """.formatted(createdAsCreatorId))
                .when().post("/imagens")
                .then().statusCode(201)
                .extract().path("id");
        long imagemId = imagemResponse.longValue();
        imagensCriadasIds.add(imagemId);

        usarToken(tokenParaCriador(criadorId + 1000000L));
        given().when().get("/templates-nuvem")
                .then().statusCode(200)
                .body("id", not(hasItem((int) templateId)));
        given().when().get("/templates-nuvem/{id}", templateId)
                .then().statusCode(404);
        given().when().delete("/templates-nuvem/{id}", templateId)
                .then().statusCode(404);
        given().when().get("/imagens/{id}", imagemId)
                .then().statusCode(404);
        given().when().delete("/imagens/{id}", imagemId)
                .then().statusCode(404);

        usarToken(tokenParaAdmin());
        given().when().delete("/templates-nuvem/{id}", templateId).then().statusCode(204);
        given().when().delete("/templates-nuvem/{id}", createdAsCreatorId).then().statusCode(204);
    }

    private String templateJson(String nome, long autorId, long formatoId, long precificacaoId) {
        return """
                {
                  "nome": "%s",
                  "descricao": "Teste de autorização por criador",
                  "idCategoria": 1,
                  "idAutor": %d,
                  "idFormato": %d,
                  "idPrecificacao": %d,
                  "ativo": true,
                  "urlAcesso": "https://example.com/template",
                  "plataforma": "Canva",
                  "requerContaPaga": false
                }
                """.formatted(nome, autorId, formatoId, precificacaoId);
    }
}
