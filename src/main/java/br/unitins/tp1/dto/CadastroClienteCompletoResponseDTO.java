package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ClienteCadastradoComDados", description = "Confirmação do cadastro completo, sem expor a senha.")
public record CadastroClienteCompletoResponseDTO(
        Long usuarioId,
        String login,
        String nome,
        String email,
        String telefone,
        String cpf,
        Set<Perfil> perfis) {

    public static CadastroClienteCompletoResponseDTO fromEntity(Usuario usuario) {
        return new CadastroClienteCompletoResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getCpf(),
                Set.copyOf(usuario.getPerfis()));
    }
}
