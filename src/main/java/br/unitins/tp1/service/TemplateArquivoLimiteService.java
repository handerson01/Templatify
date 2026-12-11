package br.unitins.tp1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class TemplateArquivoLimiteService {

    @Inject
    @ConfigProperty(name = "templatify.template.max-file-size-bytes")
    long tamanhoMaximoBytes;

    public void validar(Long tamanhoBytes) {
        if (tamanhoBytes != null && tamanhoBytes > tamanhoMaximoBytes) {
            throw new WebApplicationException(
                    "O arquivo excede o tamanho máximo configurado.",
                    Response.Status.REQUEST_ENTITY_TOO_LARGE);
        }
    }

    public long tamanhoMaximoBytes() {
        return tamanhoMaximoBytes;
    }
}
