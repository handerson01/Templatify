package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "PerfilDaConta", description = "Dados da conta autenticada e seus perfis.")
public record PerfilUsuarioResponseDTO(
        Long usuarioId,
        String login,
        String nome,
        String email,
        String telefone,
        String cpf,
        Set<Perfil> perfis,
        Long criadorId) {

    public static PerfilUsuarioResponseDTO fromEntity(Usuario usuario) {
        return new PerfilUsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getCpf(),
                Set.copyOf(usuario.getPerfis()),
                usuario.getCriador() == null ? null : usuario.getCriador().getId());
    }
}
