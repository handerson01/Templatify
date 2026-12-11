package br.unitins.tp1;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CadastroClienteDTO;
import br.unitins.tp1.repository.CompraRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@QuarkusTest
class CompraAdministracaoResourceTest extends AuthenticatedQuarkusTest {

    @Inject
    UsuarioService usuarioService;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    CompraRepository compraRepository;

    private Long clienteId;
    private Long compraId;

    @AfterEach
    @Transactional
    void removerDadosDeTeste() {
        usarToken(tokenParaAdmin());
        if (compraId != null) {
            compraRepository.deleteById(compraId);
            compraId = null;
        }
        if (clienteId != null) {
            usuarioRepository.deleteById(clienteId);
            clienteId = null;
        }
    }

    @Test
    void administradorListaTodasAsComprasComIdentificacaoDoComprador() {
        String login = "cliente-compra-" + UUID.randomUUID();
        var cliente = usuarioService.cadastrarCliente(
                new CadastroClienteDTO(login, "senha-segura-123"));
        clienteId = cliente.getId();

        usarToken(tokenParaCliente(clienteId));
        Number novoId = given()
                .contentType("application/json")
                .body("""
                        {"idsTemplates":[1]}
                        """)
                .when().post("/compras")
                .then()
                .statusCode(201)
                .extract().path("id");
        compraId = novoId.longValue();
        assertNotNull(compraId);

        removerTokenPadrao();
        given().when().get("/administracao/compras")
                .then().statusCode(401);

        usarToken(tokenParaCliente(clienteId));
        given().when().get("/administracao/compras")
                .then().statusCode(403);

        usarToken(tokenParaAdmin());
        given()
                .queryParam("pagina", 0)
                .queryParam("tamanho", 20)
                .when().get("/administracao/compras")
                .then()
                .statusCode(200)
                .body("totalElementos", greaterThanOrEqualTo(1))
                .body("conteudo.find { it.id == %d }.clienteId".formatted(compraId),
                        equalTo(clienteId.intValue()))
                .body("conteudo.find { it.id == %d }.clienteLogin".formatted(compraId),
                        equalTo(login));
    }
}
