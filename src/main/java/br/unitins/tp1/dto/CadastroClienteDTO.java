package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroClienteDTO(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(min = 8, max = 72) String senha) {
}
