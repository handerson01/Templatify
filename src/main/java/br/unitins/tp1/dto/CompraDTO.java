package br.unitins.tp1.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDaCompra", description = "Identificadores dos modelos ativos que o cliente deseja comprar.")
public record CompraDTO(
        @Schema(description = "Lista de identificadores únicos de modelos ativos.")
        @NotEmpty(message = "Informe ao menos um template para comprar.")
        List<@NotNull(message = "O ID do template é obrigatório.")
             @Positive(message = "O ID do template deve ser positivo.") Long> idsTemplates) {
}
