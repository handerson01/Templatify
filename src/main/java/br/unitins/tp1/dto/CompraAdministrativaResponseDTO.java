package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.StatusCompra;
import br.unitins.tp1.model.Usuario;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "CompraAdministrativa", description = "Compra com identificação do cliente, visível somente ao administrador.")
public record CompraAdministrativaResponseDTO(
        Long id,
        Long clienteId,
        String clienteLogin,
        String clienteNome,
        LocalDateTime dataCompra,
        StatusCompra status,
        BigDecimal valorTotal,
        String moeda,
        List<CompraItemResponseDTO> itens) {

    public static CompraAdministrativaResponseDTO fromEntity(Compra compra) {
        Usuario cliente = compra.getCliente();
        return new CompraAdministrativaResponseDTO(
                compra.getId(),
                cliente.getId(),
                cliente.getLogin(),
                cliente.getNome(),
                compra.getDataCompra(),
                compra.getStatus(),
                compra.getValorTotal(),
                compra.getMoeda(),
                compra.getItens().stream().map(CompraItemResponseDTO::fromEntity).toList());
    }
}
