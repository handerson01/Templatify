package br.unitins.tp1;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;

@QuarkusTest
class CorsSecurityTest {

    private static final String ORIGEM_PERMITIDA = "http://localhost:3000";

    @BeforeEach
    void limparAutenticacao() {
        RestAssured.requestSpecification = null;
    }

    @Test
    void origemPermitidaRecebeCabecalhosCorsESeguranca() {
        given()
                .header("Origin", ORIGEM_PERMITIDA)
                .when()
                .get("/formatos")
                .then()
                .statusCode(200)
                .header("Access-Control-Allow-Origin", equalTo(ORIGEM_PERMITIDA))
                .header("X-Content-Type-Options", equalTo("nosniff"))
                .header("X-Frame-Options", equalTo("SAMEORIGIN"))
                .header("Referrer-Policy", equalTo("no-referrer"));
    }

    @Test
    void origemNaoPermitidaERejeitadaNoPreflight() {
        Response response = given()
                .header("Origin", "https://site-nao-autorizado.example")
                .header("Access-Control-Request-Method", "GET")
                .when()
                .options("/formatos");

        response.then().statusCode(403);
        assertNull(response.getHeader("Access-Control-Allow-Origin"));
    }
}
