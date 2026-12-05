package br.unitins.tp1;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
        assertEquals("Template Instagram", json.getString("[0].nome"));
        assertEquals(0, new BigDecimal("29.90").compareTo(
                new BigDecimal(json.getString("[0].valorBase"))));
        assertEquals("Canva", json.getString("[0].formato"));
        assertEquals("https://templatify.com/instagram.jpg", json.getString("[0].imagens[0]"));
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
        assertNull(json.get("arquivoUrl"));
    }
}
