package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.TemplateNuvemDTO;
import br.unitins.tp1.dto.TemplateNuvemResponseDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Criador;
import br.unitins.tp1.model.Formato;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.model.TemplateNuvem;
import br.unitins.tp1.repository.CategoriaRepository;
import br.unitins.tp1.repository.CriadorRepository;
import br.unitins.tp1.repository.FormatoRepository;
import br.unitins.tp1.repository.PrecificacaoRepository;
import br.unitins.tp1.repository.TemplateNuvemRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class TemplateNuvemServiceImpl implements TemplateNuvemService {

    @Inject TemplateNuvemRepository repository;
    @Inject CategoriaRepository categoriaRepository;
    @Inject CriadorRepository criadorRepository;
    @Inject FormatoRepository formatoRepository;
    @Inject PrecificacaoRepository precificacaoRepository;
    @Inject TemplateAccessService accessService;

    @Override
    @Transactional
    public TemplateNuvemResponseDTO create(TemplateNuvemDTO dto) {
        TemplateNuvem entity = new TemplateNuvem();
        map(dto, entity);
        repository.persist(entity);
        return TemplateNuvemResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public TemplateNuvemResponseDTO update(Long id, TemplateNuvemDTO dto) {
        TemplateNuvem entity = findEntity(id);
        accessService.verificarAcesso(entity);
        map(dto, entity);
        return TemplateNuvemResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TemplateNuvem entity = findEntity(id);
        accessService.verificarAcesso(entity);
        repository.delete(entity);
    }

    @Override
    public TemplateNuvemResponseDTO findById(Long id) {
        TemplateNuvem entity = findEntity(id);
        accessService.verificarAcesso(entity);
        return TemplateNuvemResponseDTO.fromEntity(entity);
    }

    @Override
    public List<TemplateNuvemResponseDTO> findAll() {
        return listarVisiveis().stream().map(TemplateNuvemResponseDTO::fromEntity).toList();
    }

    @Override
    public List<TemplateNuvemResponseDTO> findByNome(String nome) {
        return buscarVisiveisPorNome(nome).stream().map(TemplateNuvemResponseDTO::fromEntity).toList();
    }

    private List<TemplateNuvem> listarVisiveis() {
        if (accessService.ehAdmin()) {
            return repository.listAll();
        }
        return repository.findAllByAutor(accessService.criadorId());
    }

    private List<TemplateNuvem> buscarVisiveisPorNome(String nome) {
        if (accessService.ehAdmin()) {
            return repository.findByNome(nome);
        }
        return repository.findByNomeAndAutor(nome, accessService.criadorId());
    }

    private TemplateNuvem findEntity(Long id) {
        TemplateNuvem entity = repository.findById(id);
        if (entity == null) throw new NotFoundException("Template na nuvem não encontrado.");
        return entity;
    }

    private void map(TemplateNuvemDTO dto, TemplateNuvem entity) {
        Categoria categoria = categoriaRepository.findById(dto.idCategoria());
        if (categoria == null) throw new NotFoundException("Categoria informada não existe.");
        if (!Boolean.TRUE.equals(categoria.getAtiva())) {
            throw new BadRequestException("Não é permitido vincular template a uma categoria inativa.");
        }
        Long autorId = accessService.autorIdParaEscrita(dto.idAutor());
        Criador autor = criadorRepository.findById(autorId);
        if (autor == null) throw new NotFoundException("Autor informado não existe.");
        Formato formato = formatoRepository.findById(dto.idFormato());
        if (formato == null) throw new NotFoundException("Formato informado não existe.");
        Precificacao precificacao = precificacaoRepository.findById(dto.idPrecificacao());
        if (precificacao == null) throw new NotFoundException("Precificação informada não existe.");

        entity.setNome(dto.nome());
        entity.setDescricao(dto.descricao());
        entity.setCategoria(categoria);
        entity.setAutor(autor);
        entity.setFormato(formato);
        entity.setPrecificacao(precificacao);
        if (dto.ativo() != null) {
            entity.setAtivo(dto.ativo());
        }
        entity.setUrlAcesso(dto.urlAcesso());
        entity.setPlataforma(dto.plataforma());
        entity.setRequerContaPaga(dto.requerContaPaga());
    }
}