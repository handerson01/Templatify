package br.unitins.tp1.exception;

import java.lang.reflect.Proxy;
import java.net.URI;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import io.quarkus.test.junit.QuarkusTest;
import br.unitins.tp1.AuthenticatedQuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@QuarkusTest
class ProblemDetailsExceptionMapperTest extends AuthenticatedQuarkusTest {

    @Test
    void validationErrorsUseProblemDetailsAndListInvalidFields() {
        given()
                .contentType("application/json")
                .body("{}")
                .when().post("/templates-arquivo")
                .then()
                .statusCode(400)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:validation-error"))
                .body("title", equalTo("Erro de validação"))
                .body("status", equalTo(400))
                .body("detail", equalTo("Um ou mais campos da requisição são inválidos."))
                .body("instance", equalTo("/templates-arquivo"))
                .body("violations.field", hasItem("nome"));
    }

    @Test
    void malformedJsonUsesProblemDetails() {
        given()
                .contentType("application/json")
                .body("{")
                .when().post("/templates-arquivo")
                .then()
                .statusCode(400)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:bad-request"))
                .body("title", equalTo("Requisição inválida"))
                .body("status", equalTo(400))
                .body("instance", equalTo("/templates-arquivo"));
    }

    @Test
    void badRequestExceptionsUseProblemDetails() {
        BadRequestExceptionMapper mapper = new BadRequestExceptionMapper();
        mapper.uriInfo = uriInfo("/templates-arquivo");

        Response response = mapper.toResponse(new BadRequestException());

        assertProblem(response, 400, "urn:templatify:problem:bad-request", "/templates-arquivo");
        assertEquals("Requisição inválida", problem(response).title());
    }

    @Test
    void notFoundExceptionsUseProblemDetails() {
        EntidadeNaoEncontradaExceptionMapper mapper = new EntidadeNaoEncontradaExceptionMapper();
        mapper.uriInfo = uriInfo("/templates-arquivo/42");

        Response response = mapper.toResponse(new EntidadeNaoEncontradaException("Template não encontrado."));

        assertProblem(response, 404, "urn:templatify:problem:not-found", "/templates-arquivo/42");
        assertEquals("Recurso não encontrado", problem(response).title());
        assertEquals("Template não encontrado.", problem(response).detail());
    }

    @Test
    void jaxRsNotFoundExceptionsUseProblemDetails() {
        NotFoundExceptionMapper mapper = new NotFoundExceptionMapper();
        mapper.uriInfo = uriInfo("/templates-nuvem/42");

        Response response = mapper.toResponse(new NotFoundException("Template na nuvem não encontrado."));

        assertProblem(response, 404, "urn:templatify:problem:not-found", "/templates-nuvem/42");
        assertEquals("Recurso não encontrado", problem(response).title());
        assertEquals("Template na nuvem não encontrado.", problem(response).detail());
    }

    @Test
    void missingCloudTemplateUsesProblemDetails() {
        given()
                .when().get("/templates-nuvem/999999")
                .then()
                .statusCode(404)
                .contentType("application/problem+json")
                .body("type", equalTo("urn:templatify:problem:not-found"))
                .body("title", equalTo("Recurso não encontrado"))
                .body("detail", equalTo("Template na nuvem não encontrado."))
                .body("instance", equalTo("/templates-nuvem/999999"));
    }

    @Test
    void categoryInUseExceptionsUseConflictProblemDetails() {
        CategoriaEmUsoExceptionMapper mapper = new CategoriaEmUsoExceptionMapper();
        mapper.uriInfo = uriInfo("/categorias/3");

        Response response = mapper.toResponse(new CategoriaEmUsoException(
                "Categoria vinculada a templates não pode ser excluída."));

        assertProblem(response, 409, "urn:templatify:problem:resource-in-use", "/categorias/3");
        assertEquals("Conflito", problem(response).title());
        assertEquals("Categoria vinculada a templates não pode ser excluída.", problem(response).detail());
    }

    @Test
    void genericWebApplicationConflictUsesProblemDetailsWithoutLeakingMessage() {
        WebApplicationExceptionMapper mapper = new WebApplicationExceptionMapper();
        mapper.uriInfo = uriInfo("/auth/usuarios");

        Response response = mapper.toResponse(new WebApplicationException(
                "Informação interna que não deve ser exposta.", Response.Status.CONFLICT));

        assertProblem(response, 409, "urn:templatify:problem:conflict", "/auth/usuarios");
        assertEquals("A operação conflita com o estado atual do recurso.", problem(response).detail());
    }

    @Test
    void requestEntityTooLargeUsesDedicatedProblemDetails() {
        WebApplicationExceptionMapper mapper = new WebApplicationExceptionMapper();
        mapper.uriInfo = uriInfo("/templates-arquivo");

        Response response = mapper.toResponse(new WebApplicationException(
                "Detalhe interno", Response.Status.REQUEST_ENTITY_TOO_LARGE));

        assertProblem(response, 413, "urn:templatify:problem:payload-too-large",
                "/templates-arquivo");
        assertEquals("Arquivo muito grande", problem(response).title());
        assertEquals("O conteúdo enviado excede o limite configurado para esta API.",
                problem(response).detail());
    }

    @Test
    void pendingCreatorLoginUsesDedicatedProblemDetails() {
        ContaPendenteExceptionMapper mapper = new ContaPendenteExceptionMapper();
        mapper.uriInfo = uriInfo("/auth/login");

        Response response = mapper.toResponse(new ContaPendenteException());

        assertProblem(response, 403, "urn:templatify:problem:account-pending", "/auth/login");
        assertEquals("Sua conta precisa ser aprovada pelo administrador.", problem(response).detail());
    }

    @Test
    void unexpectedExceptionsReturnGenericInternalProblemDetails() {
        UnhandledExceptionMapper mapper = new UnhandledExceptionMapper();
        mapper.uriInfo = uriInfo("/templates");

        Response response = mapper.toResponse(new IllegalStateException("database password"));

        assertProblem(response, 500, "urn:templatify:problem:internal-error", "/templates");
        assertEquals("Ocorreu um erro interno ao processar a requisição.", problem(response).detail());
    }

    private UriInfo uriInfo(String path) {
        return (UriInfo) Proxy.newProxyInstance(
                UriInfo.class.getClassLoader(),
                new Class<?>[] { UriInfo.class },
                (proxy, method, args) -> method.getName().equals("getRequestUri")
                        ? URI.create(path)
                        : null);
    }

    private void assertProblem(Response response, int status, String type, String instance) {
        assertEquals(status, response.getStatus());
        assertEquals(MediaType.valueOf("application/problem+json"), response.getMediaType());

        ProblemDetails problem = problem(response);
        assertEquals(type, problem.type());
        assertEquals(status, problem.status());
        assertEquals(instance, problem.instance());
    }

    private ProblemDetails problem(Response response) {
        return assertInstanceOf(ProblemDetails.class, response.getEntity());
    }
}
