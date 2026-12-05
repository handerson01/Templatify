package br.unitins.tp1.exception;

import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotAuthorizedExceptionMapper extends AbstractProblemDetailsMapper
        implements ExceptionMapper<NotAuthorizedException> {

    @Override
    public Response toResponse(NotAuthorizedException exception) {
        Response problemResponse = problem(
                "urn:templatify:problem:unauthorized",
                "Autenticação necessária",
                Response.Status.UNAUTHORIZED.getStatusCode(),
                "Credenciais inválidas ou token ausente, inválido ou expirado.",
                null);
        return Response.fromResponse(problemResponse)
                .header("WWW-Authenticate", "Bearer")
                .build();
    }
}
