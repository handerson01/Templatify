package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.TemplateArquivoDTO;
import br.unitins.tp1.dto.TemplateArquivoResponseDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Criador;
import br.unitins.tp1.model.Formato;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.repository.CategoriaRepository;
import br.unitins.tp1.repository.CriadorRepository;
import br.unitins.tp1.repository.FormatoRepository;
import br.unitins.tp1.repository.PrecificacaoRepository;
import br.unitins.tp1.repository.TemplateArquivoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class TemplateArquivoServiceImpl implements TemplateArquivoService {

    @Inject
    TemplateArquivoRepository repository;

    @Inject
    CategoriaRepository categoriaRepository;

    @Inject
    CriadorRepository criadorRepository;

    @Inject
    FormatoRepository formatoRepository;

    @Inject
    PrecificacaoRepository precificacaoRepository;

    @Inject
    TemplateAccessService accessService;

    @Override
    @Transactional
    public TemplateArquivoResponseDTO create(TemplateArquivoDTO dto) {
        TemplateArquivo entity = new TemplateArquivo();
        mapDtoToEntity(dto, entity);

        repository.persist(entity);
        return TemplateArquivoResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public TemplateArquivoResponseDTO update(Long id, TemplateArquivoDTO dto) {
        TemplateArquivo entity = repository.findById(id);
        if (entity == null) {
            throw new NotFoundException("Template não encontrado.");
        }

        accessService.verificarAcesso(entity);
        mapDtoToEntity(dto, entity);
        return TemplateArquivoResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TemplateArquivo entity = repository.findById(id);
        if (entity == null) throw new NotFoundException("Template não encontrado.");
        accessService.verificarAcesso(entity);
        repository.delete(entity);
    }

    @Override
    public TemplateArquivoResponseDTO findById(Long id) {
        TemplateArquivo entity = repository.findById(id);
        if (entity == null) {
            throw new NotFoundException("Template não encontrado.");
        }
        accessService.verificarAcesso(entity);
        return TemplateArquivoResponseDTO.fromEntity(entity);
    }

    @Override
    public List<TemplateArquivoResponseDTO> findByNome(String nome) {
        return buscarVisiveisPorNome(nome)
                .stream()
                .map(TemplateArquivoResponseDTO::fromEntity)
                .toList();
    }

    @Override
    public List<TemplateArquivoResponseDTO> findAll() {
        return listarVisiveis()
                .stream()
                .map(TemplateArquivoResponseDTO::fromEntity)
                .toList();
    }

    private List<TemplateArquivo> listarVisiveis() {
        if (accessService.ehAdmin()) return repository.listAll();
        return repository.findAllByAutor(accessService.criadorId());
    }

    private List<TemplateArquivo> buscarVisiveisPorNome(String nome) {
        if (accessService.ehAdmin()) return repository.findByNome(nome);
        return repository.findByNomeAndAutor(nome, accessService.criadorId());
    }

    private void mapDtoToEntity(TemplateArquivoDTO dto, TemplateArquivo entity) {
        Categoria categoria = categoriaRepository.findById(dto.idCategoria());
        if (categoria == null) {
            throw new NotFoundException("Categoria informada não existe.");
        }
        if (!Boolean.TRUE.equals(categoria.getAtiva())) {
            throw new BadRequestException("Não é permitido vincular template a uma categoria inativa.");
        }

        Long autorId = accessService.autorIdParaEscrita(dto.idAutor());
        Criador autor = criadorRepository.findById(autorId);
        if (autor == null) {
            throw new NotFoundException("Autor informado não existe.");
        }

        Formato formato = formatoRepository.findById(dto.idFormato());
        if (formato == null) {
            throw new NotFoundException("Formato informado não existe.");
        }

        Precificacao precificacao = precificacaoRepository.findById(dto.idPrecificacao());
        if (precificacao == null) {
            throw new NotFoundException("Precificação informada não existe.");
        }

        entity.setNome(dto.nome());
        entity.setDescricao(dto.descricao());
        entity.setFormato(formato);
        entity.setPrecificacao(precificacao);
        entity.setAtivo(dto.ativo() != null ? dto.ativo() : true);
        entity.setArquivoUrl(dto.arquivoUrl());
        entity.setTamanhoBytes(dto.tamanhoBytes());
        entity.setChecksum(dto.checksum());
        entity.setCategoria(categoria);
        entity.setAutor(autor);
    }
}