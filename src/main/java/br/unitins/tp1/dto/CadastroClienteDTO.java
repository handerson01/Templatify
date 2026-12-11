package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDeCadastroDoCliente", description = "Login e senha para criar uma conta com perfil CLIENTE.")
public record CadastroClienteDTO(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.") String senha) {
}
