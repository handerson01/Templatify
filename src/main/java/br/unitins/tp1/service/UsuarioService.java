package br.unitins.tp1.service;

import java.util.EnumSet;
import java.util.List;

import br.unitins.tp1.dto.CadastroClienteDTO;
import br.unitins.tp1.dto.CriarUsuarioDTO;
import br.unitins.tp1.dto.SolicitarContaCriadorDTO;
import br.unitins.tp1.exception.ContaPendenteException;
import br.unitins.tp1.model.Criador;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.CriadorRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    CriadorRepository criadorRepository;

    @Inject
    TokenService tokenService;

    public Usuario autenticar(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new NotAuthorizedException("Login ou senha inválidos."));
        if (!Usuario.validarSenha(senha, usuario.getSenha())) {
            throw new NotAuthorizedException("Login ou senha inválidos.");
        }
        if (usuario.getStatus() == StatusConta.PENDENTE) {
            throw new ContaPendenteException();
        }
        return usuario;
    }

    public String gerarToken(Usuario usuario) {
        return tokenService.gerarToken(usuario);
    }

    @Transactional
    public Usuario cadastrarCliente(CadastroClienteDTO dto) {
        validarLoginDisponivel(dto.login());

        Usuario usuario = new Usuario();
        usuario.setLogin(dto.login());
        usuario.setSenha(Usuario.gerarHash(dto.senha()));
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuario.setStatus(StatusConta.ATIVA);
        usuarioRepository.persist(usuario);
        return usuario;
    }

    @Transactional
    public Usuario solicitarContaCriador(SolicitarContaCriadorDTO dto) {
        validarLoginDisponivel(dto.login());

        Criador criador = new Criador();
        criador.setNome(dto.nome());
        criadorRepository.persist(criador);

        Usuario usuario = new Usuario();
        usuario.setLogin(dto.login());
        usuario.setSenha(Usuario.gerarHash(dto.senha()));
        usuario.setPerfis(EnumSet.of(Perfil.CRIADOR));
        usuario.setCriador(criador);
        usuario.setStatus(StatusConta.PENDENTE);
        usuarioRepository.persist(usuario);
        return usuario;
    }

    public List<Usuario> listarSolicitacoesCriadorPendentes() {
        return usuarioRepository.findSolicitacoesCriadorPendentes();
    }

    @Transactional
    public Usuario aprovarSolicitacaoCriador(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Solicitação de criador não encontrada.");
        }
        if (usuario.getCriador() == null || !usuario.getPerfis().contains(Perfil.CRIADOR)
                || usuario.getStatus() != StatusConta.PENDENTE) {
            throw new WebApplicationException("A conta não possui uma solicitação pendente de criador.",
                    Response.Status.CONFLICT);
        }

        usuario.setStatus(StatusConta.ATIVA);
        usuarioRepository.persist(usuario);
        return usuario;
    }

    @Transactional
    public Usuario criar(CriarUsuarioDTO dto) {
        if (usuarioRepository.findByLogin(dto.login()).isPresent()) {
            throw new WebApplicationException("Já existe uma conta com esse login.", Response.Status.CONFLICT);
        }

        EnumSet<Perfil> perfis = EnumSet.copyOf(dto.perfis());
        Criador criador = null;
        if (perfis.contains(Perfil.CRIADOR)) {
            if (dto.criadorId() == null) {
                throw new WebApplicationException("Informe criadorId para o perfil CRIADOR.",
                        Response.Status.BAD_REQUEST);
            }
            criador = criadorRepository.findById(dto.criadorId());
            if (criador == null) {
                throw new NotFoundException("Criador não encontrado.");
            }
        } else if (dto.criadorId() != null) {
            throw new WebApplicationException("criadorId só pode ser informado com o perfil CRIADOR.",
                    Response.Status.BAD_REQUEST);
        }

        if (criador != null && usuarioRepository.count("criador.id", criador.getId()) > 0) {
            throw new WebApplicationException("Esse criador já possui uma conta.", Response.Status.CONFLICT);
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(dto.login());
        usuario.setSenha(Usuario.gerarHash(dto.senha()));
        usuario.setPerfis(perfis);
        usuario.setCriador(criador);
        usuario.setStatus(StatusConta.ATIVA);
        usuarioRepository.persist(usuario);
        return usuario;
    }

    @Transactional
    public void criarAdminInicial(String login, String senha) {
        boolean adminExiste = usuarioRepository.findAll().stream()
                .anyMatch(usuario -> usuario.getPerfis().contains(Perfil.ADM));
        if (adminExiste) {
            return;
        }
        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new IllegalStateException("O login configurado para bootstrap já pertence a outra conta.");
        }

        Usuario admin = new Usuario();
        admin.setLogin(login);
        admin.setSenha(Usuario.gerarHash(senha));
        admin.setPerfis(EnumSet.of(Perfil.ADM));
        admin.setStatus(StatusConta.ATIVA);
        usuarioRepository.persist(admin);
    }

    private void validarLoginDisponivel(String login) {
        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new WebApplicationException("Já existe uma conta com esse login.", Response.Status.CONFLICT);
        }
    }
}
