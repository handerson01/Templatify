package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDoEndereco", description = "Dados postais do endereço. O cliente é determinado pelo token de acesso.")
public record EnderecoDTO(
        @NotBlank(message = "O logradouro deve ser informado.")
        @Size(max = 150, message = "O logradouro deve ter no máximo 150 caracteres.")
        String logradouro,

        @NotBlank(message = "O número deve ser informado.")
        @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
        String numero,

        @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres.")
        String complemento,

        @NotBlank(message = "O bairro deve ser informado.")
        @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres.")
        String bairro,

        @NotBlank(message = "O CEP deve ser informado.")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "Informe um CEP válido.")
        String cep,

        @NotNull(message = "O município deve ser selecionado.")
        @Positive(message = "ID de município inválido.")
        Long idMunicipio) {
}
