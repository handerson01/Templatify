package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDeConfirmacaoDaRecuperacao", description = "Token de recuperação e nova senha da conta.")
public record ConfirmarRecuperacaoSenhaDTO(
        @NotBlank(message = "O token de recuperação deve ser informado.")
        @Size(max = 64, message = "O token informado é inválido.")
        String token,

        @NotBlank(message = "A nova senha deve ser informada.")
        @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.")
        String novaSenha) {
}
