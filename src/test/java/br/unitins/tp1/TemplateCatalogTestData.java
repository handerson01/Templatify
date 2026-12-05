package br.unitins.tp1;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

final class TemplateCatalogTestData {

    private TemplateCatalogTestData() {
    }

    static long formatoId(String nome) {
        List<Map<String, Object>> formatos = given()
                .when().get("/formatos")
                .then()
                .statusCode(200)
                .extract().jsonPath().getList("");

        return formatos.stream()
                .filter(formato -> nome.equals(formato.get("nome")))
                .map(formato -> ((Number) formato.get("id")).longValue())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Formato não encontrado: " + nome));
    }

    static long precificacaoId(String valorBase) {
        BigDecimal valorEsperado = new BigDecimal(valorBase);
        List<Map<String, Object>> precificacoes = given()
                .when().get("/precificacoes")
                .then()
                .statusCode(200)
                .extract().jsonPath().getList("");

        return precificacoes.stream()
                .filter(precificacao -> valorEsperado.compareTo(
                        new BigDecimal(String.valueOf(precificacao.get("valorBase")))) == 0)
                .filter(precificacao -> "BRL".equals(precificacao.get("moeda")))
                .filter(precificacao -> precificacao.get("percentualDesconto") != null
                        && BigDecimal.ZERO.compareTo(
                                new BigDecimal(String.valueOf(precificacao.get("percentualDesconto")))) == 0)
                .filter(precificacao -> precificacao.get("inicioPromocao") == null)
                .filter(precificacao -> precificacao.get("fimPromocao") == null)
                .map(precificacao -> ((Number) precificacao.get("id")).longValue())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Precificação sem desconto não encontrada para BRL " + valorBase));
    }
}
