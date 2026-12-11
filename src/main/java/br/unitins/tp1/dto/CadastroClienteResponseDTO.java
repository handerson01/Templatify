package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ClienteCadastrado", description = "Confirmação do cadastro de cliente, sem expor a senha.")
public record CadastroClienteResponseDTO(
        Long usuarioId,
        String login,
        Set<Perfil> perfis) {

    public static CadastroClienteResponseDTO fromEntity(Usuario usuario) {
        return new CadastroClienteResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                Set.copyOf(usuario.getPerfis()));
    }
}
