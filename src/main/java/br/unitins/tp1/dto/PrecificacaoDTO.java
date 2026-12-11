package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDaPrecificacao", description = "Preço, moeda e período promocional de um modelo.")
public record PrecificacaoDTO(
        @Schema(description = "Preço base, sem desconto.", example = "29.90")
        @NotNull @DecimalMin("0.0") @Digits(integer = 17, fraction = 2) BigDecimal valorBase,
        @Schema(description = "Código da moeda com três letras.", example = "BRL")
        @NotBlank @Size(min = 3, max = 3) String moeda,
        @Schema(description = "Percentual de desconto, de 0 a 100.", example = "10.00")
        @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) BigDecimal percentualDesconto,
        @Schema(description = "Data e hora de início da promoção.")
        LocalDateTime inicioPromocao,
        @Schema(description = "Data e hora de término da promoção.")
        LocalDateTime fimPromocao) {
}