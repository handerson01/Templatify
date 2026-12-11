package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.StatusCompra;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Compra", description = "Dados da compra confirmada e dos modelos adquiridos.")
public record CompraResponseDTO(
        Long id,
        LocalDateTime dataCompra,
        StatusCompra status,
        BigDecimal valorTotal,
        String moeda,
        List<CompraItemResponseDTO> itens) {

    public static CompraResponseDTO fromEntity(Compra compra) {
        return new CompraResponseDTO(
                compra.getId(),
                compra.getDataCompra(),
                compra.getStatus(),
                compra.getValorTotal(),
                compra.getMoeda(),
                compra.getItens().stream().map(CompraItemResponseDTO::fromEntity).toList());
    }
}
