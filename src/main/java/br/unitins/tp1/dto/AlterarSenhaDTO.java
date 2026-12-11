package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDeAlteracaoDeSenha", description = "Senha atual e nova senha da conta autenticada.")
public record AlterarSenhaDTO(
        @NotBlank(message = "A senha atual deve ser informada.")
        String senhaAtual,

        @NotBlank(message = "A nova senha deve ser informada.")
        @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.")
        String novaSenha) {
}
