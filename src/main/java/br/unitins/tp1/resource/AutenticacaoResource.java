package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.AtualizarPerfilDTO;
import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.CadastroClienteDTO;
import br.unitins.tp1.dto.CadastroClienteCompletoDTO;
import br.unitins.tp1.dto.CadastroClienteCompletoResponseDTO;
import br.unitins.tp1.dto.CadastroClienteResponseDTO;
import br.unitins.tp1.dto.ConfirmarRecuperacaoSenhaDTO;
import br.unitins.tp1.dto.CriarAdministradorDTO;
import br.unitins.tp1.dto.CriarUsuarioDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.PerfilUsuarioResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.RecuperacaoSenhaResponseDTO;
import br.unitins.tp1.dto.SolicitacaoCriadorResponseDTO;
import br.unitins.tp1.dto.SolicitarRecuperacaoSenhaDTO;
import br.unitins.tp1.dto.SolicitarContaCriadorDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.exception.ContaPendenteException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import br.unitins.tp1.service.UsuarioService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Autenticação e contas", description = "Login, perfil, cadastro, recuperação de senha e administração de contas.")
public class AutenticacaoResource {

    private static final Logger LOG = Logger.getLogger(AutenticacaoResource.class);

    @Inject
    UsuarioService usuarioService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Inject
    RecuperacaoSenhaService recuperacaoSenhaService;

    @POST
    @Path("/login")
    @PermitAll
    @Operation(summary = "Entrar", description = "Autentica as credenciais e retorna um token de acesso.")
    public TokenResponseDTO login(@Valid LoginDTO dto) {
        try {
            Usuario usuario = usuarioService.autenticar(dto.login(), dto.senha());
            LOG.infof("Autenticação concluída; usuarioId=%d", usuario.getId());
            return new TokenResponseDTO(
                    usuarioService.gerarToken(usuario),
                    usuario.getLogin(),
                    usuario.getPerfis(),
                    usuario.getId());
        } catch (NotAuthorizedException exception) {
            LOG.warn("Tentativa de autenticação rejeitada por credenciais inválidas.");
            throw exception;
        } catch (ContaPendenteException exception) {
            LOG.warn("Tentativa de autenticação rejeitada por conta pendente.");
            throw exception;
        }
    }

    @GET
    @Path("/me")
    @RolesAllowed({"ADM", "CRIADOR", "CLIENTE"})
    @Operation(summary = "Consultar meu perfil", description = "Retorna os dados da conta identificada pelo token.")
    public PerfilUsuarioResponseDTO meuPerfil() {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.debugf("Perfil autenticado consultado; usuarioId=%d", usuario.getId());
        return PerfilUsuarioResponseDTO.fromEntity(usuario);
    }

    @PUT
    @Path("/me")
    @RolesAllowed({"ADM", "CRIADOR", "CLIENTE"})
    @Operation(summary = "Atualizar meu perfil", description = "Atualiza os dados pessoais da conta autenticada.")
    public PerfilUsuarioResponseDTO atualizarMeuPerfil(@Valid AtualizarPerfilDTO dto) {
        Usuario autenticado = usuarioAutenticadoService.obter();
        PerfilUsuarioResponseDTO atualizado = PerfilUsuarioResponseDTO.fromEntity(
                usuarioService.atualizarPerfil(autenticado.getId(), dto));
        LOG.infof("Perfil autenticado atualizado; usuarioId=%d", autenticado.getId());
        return atualizado;
    }

    @POST
    @Path("/me/senha")
    @RolesAllowed({"ADM", "CRIADOR", "CLIENTE"})
    @Operation(summary = "Alterar minha senha", description = "Altera a senha da conta autenticada após validar a senha atual.")
    public Response alterarMinhaSenha(@Valid AlterarSenhaDTO dto) {
        recuperacaoSenhaService.alterarSenha(dto);
        LOG.info("Senha alterada para uma conta autenticada.");
        return Response.noContent().build();
    }

    @PUT
    @Path("/me/senha")
    @RolesAllowed({"ADM", "CRIADOR", "CLIENTE"})
    @Operation(hidden = true)
    @Deprecated
    public Response alterarMinhaSenhaLegado(@Valid AlterarSenhaDTO dto) {
        return alterarMinhaSenha(dto);
    }

    @POST
    @Path("/recuperacao-senha")
    @PermitAll
    @Operation(summary = "Solicitar recuperação de senha", description = "Solicita instruções para recuperar a senha da conta.")
    public Response solicitarRecuperacaoSenha(@Valid SolicitarRecuperacaoSenhaDTO dto) {
        RecuperacaoSenhaResponseDTO response = recuperacaoSenhaService.solicitarRecuperacao(dto.email());
        LOG.info("Solicitação de recuperação de senha processada.");
        return Response.accepted(response).build();
    }

    @POST
    @Path("/recuperacao-senha/confirmar")
    @PermitAll
    @Operation(summary = "Confirmar recuperação de senha", description = "Redefine a senha usando um token válido de recuperação.")
    public Response confirmarRecuperacaoSenha(@Valid ConfirmarRecuperacaoSenhaDTO dto) {
        recuperacaoSenhaService.redefinirSenha(dto.token(), dto.novaSenha());
        LOG.info("Recuperação de senha concluída com sucesso.");
        return Response.noContent().build();
    }

    @POST
    @Path("/cadastro")
    @PermitAll
    @Operation(summary = "Cadastrar cliente", description = "Cria uma conta pública com perfil CLIENTE.")
    public Response cadastrarCliente(@Valid CadastroClienteDTO dto) {
        Usuario usuario = usuarioService.cadastrarCliente(dto);
        LOG.infof("Cliente cadastrado; usuarioId=%d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(CadastroClienteResponseDTO.fromEntity(usuario))
                .build();
    }

    @POST
    @Path("/cadastro-completo")
    @PermitAll
    @Operation(summary = "Cadastrar cliente com dados completos", description = "Cria uma conta CLIENTE com dados pessoais e endereço de contato.")
    public Response cadastrarClienteCompleto(@Valid CadastroClienteCompletoDTO dto) {
        Usuario usuario = usuarioService.cadastrarClienteCompleto(dto);
        LOG.infof("Cliente completo cadastrado; usuarioId=%d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(CadastroClienteCompletoResponseDTO.fromEntity(usuario))
                .build();
    }

    @POST
    @Path("/solicitacoes-criador")
    @PermitAll
    @Operation(summary = "Solicitar conta de criador", description = "Envia uma solicitação de cadastro como criador para aprovação administrativa.")
    public Response solicitarContaCriador(@Valid SolicitarContaCriadorDTO dto) {
        Usuario usuario = usuarioService.solicitarContaCriador(dto);
        LOG.infof("Solicitação de conta de criador criada; usuarioId=%d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(dtoSolicitacao(usuario))
                .build();
    }

    @GET
    @Path("/solicitacoes-criador")
    @RolesAllowed("ADM")
    @Operation(summary = "Listar solicitações de criador", description = "Lista, de forma paginada, as solicitações pendentes.")
    public PaginaResponseDTO<SolicitacaoCriadorResponseDTO> listarSolicitacoesCriador(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<SolicitacaoCriadorResponseDTO> solicitacoes =
                usuarioService.listarSolicitacoesCriadorPendentesPaginado(
                                paginacao.pagina(), paginacao.tamanho())
                        .mapear(AutenticacaoResource::dtoSolicitacao);
        LOG.debugf("Solicitações de criador listadas; quantidade=%d",
                solicitacoes.conteudo().size());
        return solicitacoes;
    }

    @PUT
    @Path("/solicitacoes-criador/{usuarioId}/aprovar")
    @RolesAllowed("ADM")
    @Operation(
            summary = "Aprovar solicitação de criador",
            description = "Ativa a conta de criador indicada. Repetir a aprovação de uma conta já ativa não altera novamente seu estado.")
    public SolicitacaoCriadorResponseDTO aprovarSolicitacaoCriador(@PathParam("usuarioId") Long usuarioId) {
        SolicitacaoCriadorResponseDTO solicitacao = dtoSolicitacao(
                usuarioService.aprovarSolicitacaoCriador(usuarioId));
        LOG.infof("Solicitação de criador aprovada; usuarioId=%d", usuarioId);
        return solicitacao;
    }

    @POST
    @Path("/usuarios")
    @RolesAllowed("ADM")
    @Operation(
            summary = "Criar usuário",
            description = "Cria contas CLIENTE ou CRIADOR. Para criar ADM, use POST /auth/administradores.")
    public Response criarUsuario(@Valid CriarUsuarioDTO dto) {
        Usuario usuario = usuarioService.criar(dto);
        LOG.infof("Usuário criado pelo administrador; usuarioId=%d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(new UsuarioResponseDTO(
                        usuario.getId(),
                        usuario.getLogin(),
                        usuario.getPerfis(),
                        usuario.getCriador() == null ? null : usuario.getCriador().getId()))
                .build();
    }

    @POST
    @Path("/administradores")
    @RolesAllowed("ADM")
    @Operation(
            summary = "Criar conta administradora",
            description = "Cria outra conta ADM. O perfil é atribuído pelo servidor; não envie criadorId.")
    public Response criarAdministrador(@Valid CriarAdministradorDTO dto) {
        Usuario usuario = usuarioService.criarAdministrador(dto);
        LOG.infof("Conta administradora criada; usuarioId=%d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(new UsuarioResponseDTO(
                        usuario.getId(),
                        usuario.getLogin(),
                        usuario.getPerfis(),
                        null))
                .build();
    }

    private static SolicitacaoCriadorResponseDTO dtoSolicitacao(Usuario usuario) {
        return new SolicitacaoCriadorResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getCriador().getNome(),
                usuario.getStatus());
    }
}
