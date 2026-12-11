package br.unitins.tp1.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CriacaoAdministradorPorRotaGenericaExceptionMapper
        extends AbstractProblemDetailsMapper
        implements ExceptionMapper<CriacaoAdministradorPorRotaGenericaException> {

    @Override
    public Response toResponse(CriacaoAdministradorPorRotaGenericaException exception) {
        return problem(
                "urn:templatify:problem:admin-route-required",
                "Rota específica obrigatória",
                Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getMessage(),
                null);
    }
}
