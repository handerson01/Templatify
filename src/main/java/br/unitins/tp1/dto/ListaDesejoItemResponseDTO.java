package br.unitins.tp1.dto;

import java.time.LocalDateTime;

import br.unitins.tp1.model.ItemListaDesejo;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ItemDaListaDeDesejos", description = "Item salvo na lista de desejos e situação atual do modelo.")
public record ListaDesejoItemResponseDTO(
        Long id,
        LocalDateTime adicionadoEm,
        Boolean templateDisponivel,
        TemplateBuscaDTO template) {

    public static ListaDesejoItemResponseDTO fromEntity(ItemListaDesejo item) {
        return new ListaDesejoItemResponseDTO(
                item.getId(),
                item.getAdicionadoEm(),
                Boolean.TRUE.equals(item.getTemplate().getAtivo()),
                TemplateBuscaDTO.fromEntity(item.getTemplate()));
    }
}
