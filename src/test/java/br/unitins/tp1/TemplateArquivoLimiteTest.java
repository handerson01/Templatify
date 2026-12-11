package br.unitins.tp1;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class TemplateArquivoLimiteTest extends AuthenticatedQuarkusTest {

    private Long templateCriadoId;

    @AfterEach
    void removerTemplateCriado() {
        if (templateCriadoId != null) {
            usarToken(tokenParaAdmin());
            given()
                    .when().delete("/templates-arquivo/{id}", templateCriadoId)
                    .then().statusCode(204);
            templateCriadoId = null;
        }
    }

    @Test
    void aceitaArquivoNoLimiteMaximoConfigurado() {
        Number id = given()
                .contentType("application/json")
                .body(jsonTemplate(209_715_200L))
                .when().post("/templates-arquivo")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("tamanhoBytes", equalTo(209_715_200))
                .body("$", not(hasKey("checksum")))
                .extract().path("id");
        templateCriadoId = id.longValue();
    }

    @Test
    void rejeitaArquivoAcimaDoLimiteConfigurado() {
        given()
                .contentType("application/json")
                .body(jsonTemplate(209_715_201L))
                .when().post("/templates-arquivo")
                .then()
                .statusCode(413)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:payload-too-large"))
                .body("status", equalTo(413));
    }

    @Test
    void putDeModeloDeArquivoExigeRepresentacaoCompletaDoEstado() {
        Number novoId = given()
                .contentType("application/json")
                .body(jsonTemplate(1024L, true))
                .when().post("/templates-arquivo")
                .then().statusCode(201)
                .extract().path("id");
        templateCriadoId = novoId.longValue();

        given()
                .contentType("application/json")
                .body(jsonTemplate(1024L, null))
                .when().put("/templates-arquivo/{id}", templateCriadoId)
                .then()
                .statusCode(400)
                .body("type", equalTo("urn:templatify:problem:bad-request"));

        given()
                .contentType("application/json")
                .body(jsonTemplate(1024L, false))
                .when().put("/templates-arquivo/{id}", templateCriadoId)
                .then()
                .statusCode(200)
                .body("ativo", equalTo(false));
    }

    private String jsonTemplate(long tamanhoBytes) {
        return jsonTemplate(tamanhoBytes, true);
    }

    private String jsonTemplate(long tamanhoBytes, Boolean ativo) {
        String ativoField = ativo == null ? "" : "\"ativo\": " + ativo + ",";
        return """
                {
                  "nome": "Template com limite",
                  "descricao": "Teste de limite de arquivo",
                  "idCategoria": 1,
                  "idAutor": 1,
                  "idFormato": %d,
                  "idPrecificacao": %d,
                  %s
                  "arquivoUrl": "https://example.com/template.zip",
                  "tamanhoBytes": %d
                }
                """.formatted(
                        TemplateCatalogTestData.formatoId("Canva"),
                        TemplateCatalogTestData.precificacaoId("29.90"),
                        ativoField,
                        tamanhoBytes);
    }
}
