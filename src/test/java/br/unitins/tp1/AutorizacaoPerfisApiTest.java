package br.unitins.tp1;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CadastroClienteDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@QuarkusTest
class AutorizacaoPerfisApiTest extends AuthenticatedQuarkusTest {

    @Inject
    UsuarioService usuarioService;

    @Inject
    UsuarioRepository usuarioRepository;

    private Long clienteId;

    @AfterEach
    @Transactional
    void removerCliente() {
        if (clienteId != null) {
            usuarioRepository.deleteById(clienteId);
            clienteId = null;
        }
    }

    @Test
    void endpointsPublicosFuncionamSemToken() {
        removerTokenPadrao();

        given().when().get("/catalogo/templates")
                .then().statusCode(200).body("conteudo", hasSize(4));
        given().when().get("/categorias")
                .then().statusCode(200);
        given().when().get("/formatos")
                .then().statusCode(200);
        given().queryParam("estadoId", 1).when().get("/municipios")
                .then().statusCode(200).body("conteudo.size()", greaterThanOrEqualTo(0));
    }

    @Test
    void endpointsProtegidosExigemToken() {
        removerTokenPadrao();

        given().when().get("/templates")
                .then().statusCode(401);
        given().when().get("/templates-arquivo")
                .then().statusCode(401);
        given().when().get("/templates-nuvem")
                .then().statusCode(401);
        given().when().get("/compras")
                .then().statusCode(401);
        given().when().get("/administracao/compras")
                .then().statusCode(401);
        given().when().get("/clientes")
                .then().statusCode(401);
    }

    @Test
    void clienteAcessaSomenteRecursosDeCliente() {
        Usuario cliente = criarCliente();
        usarToken(tokenParaCliente(cliente.getId()));

        given().when().get("/compras")
                .then().statusCode(200).body("conteudo", hasSize(0));
        given().when().get("/administracao/compras")
                .then().statusCode(403);
        given().when().get("/lista-desejos")
                .then().statusCode(200).body("conteudo", hasSize(0));
        given().when().get("/enderecos")
                .then().statusCode(200).body("conteudo", hasSize(0));

        given().when().get("/templates")
                .then().statusCode(403);
        given().when().get("/clientes")
                .then().statusCode(403);
        given().when().get("/precificacoes")
                .then().statusCode(403);
    }

    @Test
    void trocaDeSenhaUsaPostEPermitePutLegadoDuranteTransicao() {
        Usuario cliente = criarCliente();
        usarToken(tokenParaCliente(cliente.getId()));

        given()
                .contentType("application/json")
                .body("""
                        {"senhaAtual":"senha-segura-123","novaSenha":"senha-nova-456"}
                        """)
                .when().post("/auth/me/senha")
                .then().statusCode(204);

        String token = given()
                .contentType("application/json")
                .body("""
                        {"login":"%s","senha":"senha-nova-456"}
                        """.formatted(cliente.getLogin()))
                .when().post("/auth/login")
                .then().statusCode(200)
                .extract().path("token");

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {"senhaAtual":"senha-nova-456","novaSenha":"senha-nova-789"}
                        """)
                .when().put("/auth/me/senha")
                .then().statusCode(204);
    }

    @Test
    void criadorAcessaGestaoMasSomenteSeusTemplatesEPodeLerPrecificacoes() {
        usarToken(tokenParaCriador(1L));

        given().queryParam("tamanho", 1).when().get("/templates")
                .then()
                .statusCode(200)
                .body("conteudo", hasSize(1))
                .body("conteudo.idAutor", everyItem(equalTo(1)))
                .body("totalElementos", greaterThanOrEqualTo(1));

        given().when().get("/precificacoes")
                .then().statusCode(200);
        given().when().get("/precificacoes/1")
                .then().statusCode(403);
        given().when().get("/compras")
                .then().statusCode(403);
        given().when().get("/administracao/compras")
                .then().statusCode(403);
        given().when().get("/clientes")
                .then().statusCode(403);
    }

    @Test
    void administradorAcessaRecursosAdministrativosMasNaoRecursosDeCliente() {
        usarToken(tokenParaAdmin());

        given().when().get("/templates")
                .then().statusCode(200)
                .body("totalElementos", greaterThanOrEqualTo(4));
        given().when().get("/clientes")
                .then().statusCode(200);
        given().when().get("/auth/solicitacoes-criador")
                .then().statusCode(200);

        given().when().get("/compras")
                .then().statusCode(403);
        given().when().get("/administracao/compras")
                .then().statusCode(200);
        given().when().get("/lista-desejos")
                .then().statusCode(403);
    }

    private Usuario criarCliente() {
        Usuario cliente = usuarioService.cadastrarCliente(
                new CadastroClienteDTO(
                        "cliente-perfil-" + UUID.randomUUID(),
                        "senha-segura-123"));
        clienteId = cliente.getId();
        return cliente;
    }
}
