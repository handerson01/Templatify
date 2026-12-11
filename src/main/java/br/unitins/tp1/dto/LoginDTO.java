package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "CredenciaisDeAcesso", description = "Credenciais usadas para autenticar uma conta.")
public record LoginDTO(
        @Schema(description = "Login da conta.")
        @NotBlank(message = "Login é obrigatório") String login,
        @Schema(description = "Senha da conta.", format = "password")
        @NotBlank(message = "Senha é obrigatória") String senha) {
}
