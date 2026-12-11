package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.TemplateBuscaDTO;
import br.unitins.tp1.dto.TemplateDetalheDTO;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.repository.TemplateRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class TemplateCatalogoServiceImpl implements TemplateCatalogoService {

    @Inject
    TemplateRepository repository;

    @Override
    @Transactional
    public List<TemplateBuscaDTO> buscar(String nome) {
        return repository.findAtivos(nome).stream()
                .map(TemplateBuscaDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public PaginaResponseDTO<TemplateBuscaDTO> buscarPaginado(
            String nome, int pagina, int tamanho) {
        return repository.findAtivosPaginado(nome, pagina, tamanho)
                .mapear(TemplateBuscaDTO::fromEntity);
    }

    @Override
    @Transactional
    public TemplateDetalheDTO buscarPorId(Long id) {
        Template template = repository.findById(id);
        if (template == null || !Boolean.TRUE.equals(template.getAtivo())) {
            throw new NotFoundException("Template não encontrado.");
        }
        return TemplateDetalheDTO.fromEntity(template);
    }
}
