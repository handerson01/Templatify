package br.unitins.tp1;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class OpenApiPortugueseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void documentoOpenApiApresentaTituloGruposEOperacoesEmPortugues() throws Exception {
        String conteudo = given()
                .queryParam("format", "json")
                .when().get("/q/openapi")
                .then()
                .statusCode(200)
                .extract().asString();
        JsonNode documento = objectMapper.readTree(conteudo);

        assertEquals("Templatify - API de modelos digitais",
                documento.path("info").path("title").asText());
        assertEquals("1.0.0-SNAPSHOT", documento.path("info").path("version").asText());

        JsonNode formatos = documento.path("paths").path("/formatos").path("get");
        assertEquals("Listar formatos", formatos.path("summary").asText());
        assertEquals("Formatos", formatos.path("tags").get(0).asText());

        JsonNode imagem = documento.path("paths").path("/imagens").path("get");
        assertEquals("Listar imagens", imagem.path("summary").asText());
        assertEquals("Imagens", imagem.path("tags").get(0).asText());

        JsonNode precificacao = documento.path("paths").path("/precificacoes").path("get");
        assertEquals("Listar precificações", precificacao.path("summary").asText());
        assertEquals("Precificações", precificacao.path("tags").get(0).asText());

        JsonNode arquivo = documento.path("paths").path("/templates-arquivo").path("get");
        assertEquals("Listar modelos de arquivo", arquivo.path("summary").asText());
        assertEquals("Modelos de arquivo", arquivo.path("tags").get(0).asText());

        JsonNode nuvem = documento.path("paths").path("/templates-nuvem").path("get");
        assertEquals("Listar modelos na nuvem", nuvem.path("summary").asText());
        assertEquals("Modelos na nuvem", nuvem.path("tags").get(0).asText());

        JsonNode compraAdministrador = documento.path("paths")
                .path("/administracao/compras")
                .path("get");
        assertEquals("Listar todas as compras", compraAdministrador.path("summary").asText());
        assertEquals("Administração de compras", compraAdministrador.path("tags").get(0).asText());
    }

    @Test
    void documentacaoUsaParametrosPortuguesesEOcultaAliasesLegados() throws Exception {
        String conteudo = given()
                .queryParam("format", "json")
                .when().get("/q/openapi")
                .then()
                .statusCode(200)
                .extract().asString();
        JsonNode documento = objectMapper.readTree(conteudo);
        JsonNode parametros = documento.path("paths")
                .path("/catalogo/templates")
                .path("get")
                .path("parameters");

        List<String> nomes = new ArrayList<>();
        parametros.forEach(parametro -> nomes.add(parametro.path("name").asText()));
        assertTrue(nomes.contains("pagina"));
        assertTrue(nomes.contains("tamanho"));
        assertFalse(nomes.contains("page"));
        assertFalse(nomes.contains("size"));

        JsonNode trocaSenha = documento.path("paths").path("/auth/me/senha");
        assertTrue(trocaSenha.has("post"));
        assertFalse(trocaSenha.has("put"));
    }

    @Test
    void tituloDaPaginaSwaggerEstaEmPortugues() {
        String html = given()
                .when().get("/q/swagger-ui/")
                .then()
                .statusCode(200)
                .extract().asString();

        assertTrue(html.contains("<title>Documentação da API Templatify</title>"));
    }
}
