package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDoNovoAdministrador", description = "Login e senha para criar uma conta com perfil ADM.")
public record CriarAdministradorDTO(
        @NotBlank(message = "O login deve ser informado.")
        @Size(max = 100, message = "O login deve ter no máximo 100 caracteres.")
        String login,

        @NotBlank(message = "A senha deve ser informada.")
        @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.")
        String senha) {
}
