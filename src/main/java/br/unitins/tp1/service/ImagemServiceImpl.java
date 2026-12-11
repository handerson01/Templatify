package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.ImagemDTO;
import br.unitins.tp1.dto.ImagemResponseDTO;
import br.unitins.tp1.model.Imagem;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.repository.ImagemRepository;
import br.unitins.tp1.repository.TemplateRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ImagemServiceImpl implements ImagemService {

    @Inject ImagemRepository repository;
    @Inject TemplateRepository templateRepository;
    @Inject TemplateAccessService accessService;

    @Override
    @Transactional
    public ImagemResponseDTO create(ImagemDTO dto) {
        Imagem entity = new Imagem();
        map(dto, entity);
        repository.persist(entity);
        return ImagemResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public ImagemResponseDTO update(Long id, ImagemDTO dto) {
        Imagem entity = findEntity(id);
        accessService.verificarAcesso(entity.getTemplate());
        verificarTemplateDestino(dto.idTemplate());
        map(dto, entity);
        return ImagemResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Imagem entity = findEntity(id);
        accessService.verificarAcesso(entity.getTemplate());
        repository.delete(entity);
    }

    @Override
    public ImagemResponseDTO findById(Long id) {
        Imagem entity = findEntity(id);
        accessService.verificarAcesso(entity.getTemplate());
        return ImagemResponseDTO.fromEntity(entity);
    }

    @Override
    public List<ImagemResponseDTO> findAll() {
        return imagensVisiveis().stream().map(ImagemResponseDTO::fromEntity).toList();
    }

    @Override
    public List<ImagemResponseDTO> findByTemplate(Long idTemplate) {
        List<Imagem> imagens;
        if (accessService.ehAdmin()) {
            imagens = repository.findByTemplate(idTemplate);
        } else {
            imagens = repository.findByTemplateAndCriador(idTemplate, accessService.criadorId());
        }
        return imagens.stream().map(ImagemResponseDTO::fromEntity).toList();
    }

    @Override
    public PaginaResponseDTO<ImagemResponseDTO> findAllPaginado(
            int pagina, int tamanho) {
        return repository.findAllPaginado(
                        accessService.ehAdmin() ? null : accessService.criadorId(),
                        pagina,
                        tamanho)
                .mapear(ImagemResponseDTO::fromEntity);
    }

    @Override
    public PaginaResponseDTO<ImagemResponseDTO> findByTemplatePaginado(
            Long idTemplate, int pagina, int tamanho) {
        return repository.findByTemplatePaginado(
                        idTemplate,
                        accessService.ehAdmin() ? null : accessService.criadorId(),
                        pagina,
                        tamanho)
                .mapear(ImagemResponseDTO::fromEntity);
    }

    private List<Imagem> imagensVisiveis() {
        if (accessService.ehAdmin()) return repository.listAll();
        return repository.findByCriador(accessService.criadorId());
    }

    private void verificarTemplateDestino(Long templateId) {
        Template template = templateRepository.findById(templateId);
        if (template == null) throw new NotFoundException("Template informado não existe.");
        accessService.verificarAcesso(template);
    }

    private Imagem findEntity(Long id) {
        Imagem entity = repository.findById(id);
        if (entity == null) throw new NotFoundException("Imagem não encontrada.");
        return entity;
    }

    private void map(ImagemDTO dto, Imagem entity) {
        Template template = templateRepository.findById(dto.idTemplate());
        if (template == null) throw new NotFoundException("Template informado não existe.");
        accessService.verificarAcesso(template);
        entity.setUrl(dto.url());
        entity.setDescricao(dto.descricao());
        entity.setTemplate(template);
    }
}