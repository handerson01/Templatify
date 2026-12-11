package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDaNovaConta", description = "Dados para o administrador cadastrar uma conta CLIENTE ou CRIADOR.")
public record CriarUsuarioDTO(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.") String senha,
        @NotEmpty Set<Perfil> perfis,
        Long criadorId) {
}
