package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.TemplateResponseDTO;
import br.unitins.tp1.model.Template;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class TemplateAccessService {

    @Inject
    SecurityIdentity identity;

    @Inject
    JsonWebToken jwt;

    public Long autorIdParaEscrita(Long autorSolicitado) {
        if (identity.hasRole("ADM")) {
            if (autorSolicitado == null) {
                throw new BadRequestException("Informe o autor do template.");
            }
            return autorSolicitado;
        }
        if (!identity.hasRole("CRIADOR")) {
            throw new ForbiddenException("Perfil sem permissão para gerenciar templates.");
        }
        return criadorIdAutenticado();
    }

    public boolean ehAdmin() {
        return identity.hasRole("ADM");
    }

    public Long criadorId() {
        return criadorIdAutenticado();
    }

    public void verificarAcesso(Template template) {
        verificarAutor(template.getAutor() == null ? null : template.getAutor().getId());
    }

    public void verificarAutor(Long autorId) {
        if (identity.hasRole("ADM")) {
            return;
        }
        if (!identity.hasRole("CRIADOR")) {
            throw new ForbiddenException("Perfil sem permissão para gerenciar templates.");
        }
        if (autorId == null || !autorId.equals(criadorIdAutenticado())) {
            throw new NotFoundException("Template não encontrado.");
        }
    }

    public List<TemplateResponseDTO> somenteDtosDoCriador(List<TemplateResponseDTO> templates) {
        if (identity.hasRole("ADM")) {
            return templates;
        }
        if (!identity.hasRole("CRIADOR")) {
            throw new ForbiddenException("Perfil sem permissão para gerenciar templates.");
        }
        Long criadorId = criadorIdAutenticado();
        return templates.stream()
                .filter(template -> criadorId.equals(template.idAutor()))
                .toList();
    }

    private Long criadorIdAutenticado() {
        Object claim = jwt.getClaim("criadorId");
        if (claim == null) {
            throw new NotAuthorizedException("O token não está vinculado a um criador.");
        }
        try {
            return Long.valueOf(claim.toString());
        } catch (NumberFormatException exception) {
            throw new NotAuthorizedException("Token inválido.");
        }
    }
}
