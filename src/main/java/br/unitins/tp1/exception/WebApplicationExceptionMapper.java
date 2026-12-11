package br.unitins.tp1.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class WebApplicationExceptionMapper extends AbstractProblemDetailsMapper
        implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse().getStatus();
        if (status < 400 || status > 599) {
            status = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        }

        String type = "urn:templatify:problem:request-error";
        String title = "Requisição não processada";
        String detail = "A requisição não pôde ser processada.";
        if (status == Response.Status.BAD_REQUEST.getStatusCode()) {
            type = "urn:templatify:problem:bad-request";
            title = "Requisição inválida";
            detail = "A requisição não pôde ser processada.";
        } else if (status == Response.Status.CONFLICT.getStatusCode()) {
            type = "urn:templatify:problem:conflict";
            title = "Conflito";
            detail = "A operação conflita com o estado atual do recurso.";
        } else if (status == Response.Status.NOT_IMPLEMENTED.getStatusCode()) {
            type = "urn:templatify:problem:not-implemented";
            title = "Operação não implementada";
            detail = "Esta operação ainda não está disponível.";
        } else if (status == Response.Status.REQUEST_ENTITY_TOO_LARGE.getStatusCode()) {
            type = "urn:templatify:problem:payload-too-large";
            title = "Arquivo muito grande";
            detail = "O conteúdo enviado excede o limite configurado para esta API.";
        } else if (status >= 500) {
            type = "urn:templatify:problem:internal-error";
            title = "Erro interno";
            detail = "Ocorreu um erro interno ao processar a requisição.";
        }

        Response problemResponse = problem(type, title, status, detail, null);
        Response.ResponseBuilder response = Response.fromResponse(problemResponse);
        if (status == Response.Status.UNAUTHORIZED.getStatusCode()) {
            String challenge = exception.getResponse().getHeaderString(HttpHeaders.WWW_AUTHENTICATE);
            response.header(HttpHeaders.WWW_AUTHENTICATE, challenge == null ? "Bearer" : challenge);
        }
        return response.build();
    }
}
