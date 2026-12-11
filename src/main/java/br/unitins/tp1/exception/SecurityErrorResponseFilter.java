package br.unitins.tp1.exception;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.Provider;

@Provider
public class SecurityErrorResponseFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        int status = response.getStatus();
        if ((status != 401 && status != 403) || response.getEntity() instanceof ProblemDetails) {
            return;
        }

        boolean unauthorized = status == 401;
        response.setEntity(new ProblemDetails(
                unauthorized
                        ? "urn:templatify:problem:unauthorized"
                        : "urn:templatify:problem:forbidden",
                unauthorized ? "Autenticação necessária" : "Acesso negado",
                status,
                unauthorized
                        ? "Credenciais inválidas ou token ausente, inválido ou expirado."
                        : "Seu perfil não tem permissão para executar esta operação.",
                request.getUriInfo().getRequestUri().getPath(),
                null));
        response.getHeaders().putSingle(
                HttpHeaders.CONTENT_TYPE,
                MediaType.valueOf("application/problem+json"));

        if (unauthorized && response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE) == null) {
            response.getHeaders().putSingle(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
    }
}
