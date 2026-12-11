package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ContaDeCliente", description = "Dados administrativos de uma conta com perfil CLIENTE, sem incluir a senha.")
public record ClienteResponseDTO(
        Long usuarioId,
        String login,
        String nome,
        String email,
        String telefone,
        String cpf,
        Set<Perfil> perfis,
        StatusConta status,
        Long criadorId) {

    public static ClienteResponseDTO fromEntity(Usuario usuario) {
        return new ClienteResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getCpf(),
                Set.copyOf(usuario.getPerfis()),
                usuario.getStatus(),
                usuario.getCriador() == null ? null : usuario.getCriador().getId());
    }
}
