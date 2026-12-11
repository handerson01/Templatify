package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.MunicipioRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository enderecoRepository;

    @Inject
    MunicipioRepository municipioRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    ClienteAutenticadoService clienteAutenticadoService;

    @Inject
    SecurityIdentity identity;

    @Override
    public List<EnderecoResponseDTO> listarAcessiveis() {
        if (identity.hasRole(Perfil.ADM.name())) {
            return enderecoRepository.findByClientesAtivos().stream()
                    .map(EnderecoResponseDTO::fromEntity)
                    .toList();
        }

        Usuario cliente = clienteAutenticadoService.obterCliente();
        return enderecoRepository.findByCliente(cliente.getId()).stream()
                .map(EnderecoResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public PaginaResponseDTO<EnderecoResponseDTO> listarAcessiveisPaginado(
            int pagina, int tamanho) {
        if (identity.hasRole(Perfil.ADM.name())) {
            return enderecoRepository.findByClientesAtivosPaginado(pagina, tamanho)
                    .mapear(EnderecoResponseDTO::fromEntity);
        }

        Usuario cliente = clienteAutenticadoService.obterCliente();
        return enderecoRepository.findByClientePaginado(
                        cliente.getId(), pagina, tamanho)
                .mapear(EnderecoResponseDTO::fromEntity);
    }

    @Override
    public EnderecoResponseDTO buscarAcessivel(Long enderecoId) {
        if (identity.hasRole(Perfil.ADM.name())) {
            Endereco endereco = enderecoRepository.findByIdAndClienteAtivo(enderecoId);
            if (endereco == null) {
                throw new NotFoundException("Endereço não encontrado.");
            }
            return EnderecoResponseDTO.fromEntity(endereco);
        }

        Usuario cliente = clienteAutenticadoService.obterCliente();
        Endereco endereco = enderecoRepository.findByIdAndCliente(enderecoId, cliente.getId());
        if (endereco == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        return EnderecoResponseDTO.fromEntity(endereco);
    }

    @Override
    public List<EnderecoResponseDTO> listarDoClienteParaAdm(Long clienteId) {
        if (!identity.hasRole(Perfil.ADM.name())) {
            throw new ForbiddenException("Somente administradores podem consultar endereços de outros clientes.");
        }

        Usuario cliente = usuarioRepository.findById(clienteId);
        if (cliente == null || !cliente.getPerfis().contains(Perfil.CLIENTE)
                || cliente.getStatus() != StatusConta.ATIVA) {
            throw new NotFoundException("Cliente não encontrado.");
        }

        return enderecoRepository.findByCliente(cliente.getId()).stream()
                .map(EnderecoResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public PaginaResponseDTO<EnderecoResponseDTO> listarDoClienteParaAdmPaginado(
            Long clienteId, int pagina, int tamanho) {
        if (!identity.hasRole(Perfil.ADM.name())) {
            throw new ForbiddenException("Somente administradores podem consultar endereços de outros clientes.");
        }

        Usuario cliente = usuarioRepository.findById(clienteId);
        if (cliente == null || !cliente.getPerfis().contains(Perfil.CLIENTE)
                || cliente.getStatus() != StatusConta.ATIVA) {
            throw new NotFoundException("Cliente não encontrado.");
        }

        return enderecoRepository.findByClientePaginado(cliente.getId(), pagina, tamanho)
                .mapear(EnderecoResponseDTO::fromEntity);
    }

    @Override
    @Transactional
    public EnderecoResponseDTO criar(EnderecoDTO dto) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        Municipio municipio = municipioRepository.findById(dto.idMunicipio());
        if (municipio == null) {
            throw new NotFoundException("Município não encontrado.");
        }

        Endereco endereco = new Endereco();
        endereco.setLogradouro(dto.logradouro().trim());
        endereco.setNumero(dto.numero().trim());
        endereco.setComplemento(dto.complemento() == null ? null : dto.complemento().trim());
        endereco.setBairro(dto.bairro().trim());
        endereco.setCep(dto.cep().trim());
        endereco.setMunicipio(municipio);
        endereco.setCliente(cliente);
        enderecoRepository.persist(endereco);
        return EnderecoResponseDTO.fromEntity(endereco);
    }

    @Override
    @Transactional
    public void deletarDoClienteAutenticado(Long enderecoId) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        Endereco endereco = enderecoRepository.findByIdAndCliente(enderecoId, cliente.getId());
        if (endereco == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        enderecoRepository.delete(endereco);
    }

}
