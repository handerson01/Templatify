package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.dto.ListaDesejoItemResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.ItemListaDesejo;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ListaDesejoRepository;
import br.unitins.tp1.repository.TemplateRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejoServiceImpl implements ListaDesejoService {

    @Inject
    ListaDesejoRepository repository;

    @Inject
    TemplateRepository templateRepository;

    @Inject
    ClienteAutenticadoService clienteAutenticadoService;

    @Override
    @Transactional
    public List<ListaDesejoItemResponseDTO> listarDoClienteAutenticado() {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        return repository.findByUsuario(cliente.getId()).stream()
                .map(ListaDesejoItemResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public PaginaResponseDTO<ListaDesejoItemResponseDTO> listarDoClienteAutenticadoPaginado(
            int pagina, int tamanho) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        return repository.findByUsuarioPaginado(cliente.getId(), pagina, tamanho)
                .mapear(ListaDesejoItemResponseDTO::fromEntity);
    }

    @Override
    @Transactional
    public void adicionarTemplate(Long templateId) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        Template template = templateRepository.findAtivoById(templateId);
        if (template == null) {
            throw new NotFoundException("Template ativo não encontrado.");
        }

        if (repository.existsByUsuarioAndTemplate(cliente.getId(), templateId)) {
            return;
        }

        ItemListaDesejo item = new ItemListaDesejo();
        item.setUsuario(cliente);
        item.setTemplate(template);
        item.setAdicionadoEm(LocalDateTime.now());
        repository.persist(item);
    }

    @Override
    @Transactional
    public void removerTemplate(Long templateId) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        if (!repository.deleteByUsuarioAndTemplate(cliente.getId(), templateId)) {
            throw new NotFoundException("Template não encontrado na sua lista de desejos.");
        }
    }
}
