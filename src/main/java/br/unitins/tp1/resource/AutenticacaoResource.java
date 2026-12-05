package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.CadastroClienteDTO;
import br.unitins.tp1.dto.CriarUsuarioDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.SolicitacaoCriadorResponseDTO;
import br.unitins.tp1.dto.SolicitarContaCriadorDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    @Inject
    UsuarioService usuarioService;

    @POST
    @Path("/login")
    @PermitAll
    public TokenResponseDTO login(@Valid LoginDTO dto) {
        Usuario usuario = usuarioService.autenticar(dto.login(), dto.senha());
        return new TokenResponseDTO(
                usuarioService.gerarToken(usuario),
                usuario.getLogin(),
                usuario.getPerfis(),
                usuario.getId());
    }

    @POST
    @Path("/cadastro")
    @PermitAll
    public Response cadastrarCliente(@Valid CadastroClienteDTO dto) {
        Usuario usuario = usuarioService.cadastrarCliente(dto);
        return Response.status(Response.Status.CREATED)
                .entity(new UsuarioResponseDTO(
                        usuario.getId(),
                        usuario.getLogin(),
                        usuario.getPerfis(),
                        null))
                .build();
    }

    @POST
    @Path("/solicitacoes-criador")
    @PermitAll
    public Response solicitarContaCriador(@Valid SolicitarContaCriadorDTO dto) {
        Usuario usuario = usuarioService.solicitarContaCriador(dto);
        return Response.status(Response.Status.CREATED)
                .entity(dtoSolicitacao(usuario))
                .build();
    }

    @GET
    @Path("/solicitacoes-criador")
    @RolesAllowed("ADM")
    public List<SolicitacaoCriadorResponseDTO> listarSolicitacoesCriador() {
        return usuarioService.listarSolicitacoesCriadorPendentes().stream()
                .map(AutenticacaoResource::dtoSolicitacao)
                .toList();
    }

    @PUT
    @Path("/solicitacoes-criador/{usuarioId}/aprovar")
    @RolesAllowed("ADM")
    public SolicitacaoCriadorResponseDTO aprovarSolicitacaoCriador(@PathParam("usuarioId") Long usuarioId) {
        return dtoSolicitacao(usuarioService.aprovarSolicitacaoCriador(usuarioId));
    }

    @POST
    @Path("/usuarios")
    @RolesAllowed("ADM")
    public Response criarUsuario(@Valid CriarUsuarioDTO dto) {
        Usuario usuario = usuarioService.criar(dto);
        return Response.status(Response.Status.CREATED)
                .entity(new UsuarioResponseDTO(
                        usuario.getId(),
                        usuario.getLogin(),
                        usuario.getPerfis(),
                        usuario.getCriador() == null ? null : usuario.getCriador().getId()))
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
