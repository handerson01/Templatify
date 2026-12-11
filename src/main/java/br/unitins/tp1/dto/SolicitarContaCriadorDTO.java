package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDaSolicitacaoDeCriador", description = "Dados para solicitar uma conta de criador sujeita à aprovação.")
public record SolicitarContaCriadorDTO(
        @NotBlank @Size(max = 255) String nome,
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.") String senha) {
}
