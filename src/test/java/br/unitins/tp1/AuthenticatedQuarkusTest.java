package br.unitins.tp1;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.smallrye.jwt.build.Jwt;

public abstract class AuthenticatedQuarkusTest {

    @BeforeEach
    void authenticateAsAdmin() {
        RestAssured.requestSpecification = null;
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .addHeader("Authorization", "Bearer " + tokenParaAdmin())
                .build();
    }

    protected String tokenParaAdmin() {
        Instant now = Instant.now();
        return Jwt.issuer("templatify.unitins.br")
                .subject("1")
                .upn("test-admin")
                .groups("ADM")
                .claim("aud", "templatify-api")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .sign();
    }

    protected String tokenParaCriador(Long criadorId) {
        Instant now = Instant.now();
        return Jwt.issuer("templatify.unitins.br")
                .subject("2")
                .upn("test-criador")
                .groups("CRIADOR")
                .claim("criadorId", criadorId)
                .claim("aud", "templatify-api")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .sign();
    }

    protected String tokenParaCliente(Long usuarioId) {
        Instant now = Instant.now();
        return Jwt.issuer("templatify.unitins.br")
                .subject(usuarioId.toString())
                .upn("test-cliente")
                .groups("CLIENTE")
                .claim("userId", usuarioId)
                .claim("aud", "templatify-api")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .sign();
    }

    protected void usarToken(String token) {
        RestAssured.requestSpecification = null;
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    protected void removerTokenPadrao() {
        RestAssured.requestSpecification = null;
    }
}
