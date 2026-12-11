package br.unitins.tp1.dto;

import br.unitins.tp1.validation.CpfValido;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDeCadastroCompletoDoCliente", description = "Credenciais e dados pessoais para criar uma conta de cliente.")
public record CadastroClienteCompletoDTO(
        @NotBlank(message = "O login deve ser informado.")
        @Size(max = 100, message = "O login deve ter no máximo 100 caracteres.")
        String login,

        @NotBlank(message = "A senha deve ser informada.")
        @Size(min = 8, max = 72, message = "A senha deve ter no mínimo 8 caracteres e no máximo 72.")
        String senha,

        @NotBlank(message = "O nome deve ser informado.")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail deve ser informado.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @NotBlank(message = "O telefone deve ser informado.")
        @Pattern(regexp = "(?=.*\\d)\\+?[0-9() .-]{8,20}", message = "Informe um telefone válido.")
        String telefone,

        @NotBlank(message = "O CPF deve ser informado.")
        @CpfValido
        String cpf) {
}
