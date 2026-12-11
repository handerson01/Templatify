package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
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
import br.unitins.tp1.repository.ItemCompraRepository;
import br.unitins.tp1.repository.ListaDesejoRepository;
import br.unitins.tp1.repository.PrecificacaoRepository;
import br.unitins.tp1.repository.TemplateNuvemRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class TemplateNuvemServiceImpl implements TemplateNuvemService {

    @Inject TemplateNuvemRepository repository;
    @Inject CategoriaRepository categoriaRepository;
    @Inject CriadorRepository criadorRepository;
    @Inject FormatoRepository formatoRepository;
    @Inject PrecificacaoRepository precificacaoRepository;
    @Inject ItemCompraRepository itemCompraRepository;
    @Inject ListaDesejoRepository listaDesejoRepository;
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
        if (dto.ativo() == null) {
            throw new BadRequestException("O campo ativo deve ser informado ao substituir um modelo na nuvem.");
        }
        map(dto, entity);
        return TemplateNuvemResponseDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TemplateNuvem entity = findEntity(id);
        accessService.verificarAcesso(entity);
        if (itemCompraRepository.existsByTemplate(id)) {
            throw new WebApplicationException(
                    "Não é possível excluir um template que já foi comprado.",
                    Response.Status.CONFLICT);
        }
        listaDesejoRepository.deleteByTemplate(id);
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

    @Override
    public PaginaResponseDTO<TemplateNuvemResponseDTO> findAllPaginado(
            int pagina, int tamanho) {
        return repository.findAllPaginado(
                        accessService.ehAdmin() ? null : accessService.criadorId(),
                        pagina,
                        tamanho)
                .mapear(TemplateNuvemResponseDTO::fromEntity);
    }

    @Override
    public PaginaResponseDTO<TemplateNuvemResponseDTO> findByNomePaginado(
            String nome, int pagina, int tamanho) {
        return repository.findByNomePaginado(
                        nome,
                        accessService.ehAdmin() ? null : accessService.criadorId(),
                        pagina,
                        tamanho)
                .mapear(TemplateNuvemResponseDTO::fromEntity);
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