package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SolicitacaoDeRecuperacaoDeSenha", description = "E-mail da conta que deseja recuperar.")
public record SolicitarRecuperacaoSenhaDTO(
        @NotBlank(message = "O e-mail deve ser informado.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email) {
}
