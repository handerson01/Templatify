package br.unitins.tp1;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@QuarkusTest
class TemplateCatalogoResourceHttpTest extends AuthenticatedQuarkusTest {

    @Test
    void buscaTemplatesRetornaDadosComerciaisEImagem() {
        String response = given()
                .queryParam("nome", "Instagram")
                .when().get("/catalogo/templates")
                .then()
                .statusCode(200)
                .extract().asString();

        JsonPath json = JsonPath.from(response);
        assertEquals("Template Instagram", json.getString("conteudo[0].nome"));
        assertEquals(0, new BigDecimal("29.90").compareTo(
                new BigDecimal(json.getString("conteudo[0].valorBase"))));
        assertEquals("Canva", json.getString("conteudo[0].formato"));
        assertEquals("https://templatify.com/instagram.jpg",
                json.getString("conteudo[0].imagens[0]"));
        assertEquals(0, json.getInt("pagina"));
        assertEquals(20, json.getInt("tamanho"));
        assertEquals(1, json.getLong("totalElementos"));
    }

    @Test
    void buscaPorIdRetornaDetalheDoTemplate() {
        String response = given()
                .when().get("/catalogo/templates/1")
                .then()
                .statusCode(200)
                .extract().asString();

        JsonPath json = JsonPath.from(response);
        assertEquals(1L, json.getLong("id"));
        assertEquals("Template Instagram", json.getString("nome"));
        assertEquals("ARQUIVO", json.getString("tipo"));
        assertEquals("https://templatify.com/instagram.jpg", json.getString("imagens[0].url"));
        assertEquals(1024000L, json.getLong("tamanhoBytes"));
        assertEquals(0, new BigDecimal("1.02").compareTo(new BigDecimal(json.getString("tamanhoMb"))));
        assertNull(json.get("arquivoUrl"));
    }

    @Test
    void paginacaoRetornaMetadadosEPermitePaginaVazia() {
        given()
                .queryParam("pagina", 0)
                .queryParam("tamanho", 2)
                .when().get("/catalogo/templates")
                .then()
                .statusCode(200)
                .body("conteudo", hasSize(2))
                .body("pagina", equalTo(0))
                .body("tamanho", equalTo(2))
                .body("totalElementos", equalTo(4))
                .body("totalPaginas", equalTo(2))
                .body("primeira", equalTo(true))
                .body("ultima", equalTo(false));

        given()
                .queryParam("pagina", 2)
                .queryParam("tamanho", 2)
                .when().get("/catalogo/templates")
                .then()
                .statusCode(200)
                .body("conteudo", hasSize(0))
                .body("pagina", equalTo(2))
                .body("totalElementos", equalTo(4))
                .body("ultima", equalTo(true));
    }

    @Test
    void paginacaoRejeitaValoresForaDosLimites() {
        given()
                .queryParam("pagina", -1)
                .when().get("/catalogo/templates")
                .then()
                .statusCode(400)
                .body("type", equalTo("urn:templatify:problem:validation-error"));

        given()
                .queryParam("tamanho", 0)
                .when().get("/catalogo/templates")
                .then()
                .statusCode(400);

        given()
                .queryParam("tamanho", 101)
                .when().get("/catalogo/templates")
                .then()
                .statusCode(400);
    }

    @Test
    void parametrosAntigosDePaginacaoContinuamFuncionando() {
        given()
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when().get("/catalogo/templates")
                .then()
                .statusCode(200)
                .body("pagina", equalTo(0))
                .body("tamanho", equalTo(2))
                .body("conteudo", hasSize(2));
    }
}
