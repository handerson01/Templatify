package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.TemplateNuvem;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ModeloNaNuvem", description = "Representação de um modelo disponibilizado por uma plataforma de nuvem.")
public record TemplateNuvemResponseDTO(
        Long id,
        String nome,
        String descricao,
        Long idCategoria,
        Long idAutor,
        Long idFormato,
        Long idPrecificacao,
        BigDecimal valorBase,
        String moeda,
        Boolean ativo,
        String urlAcesso,
        String plataforma,
        Boolean requerContaPaga) {

    public static TemplateNuvemResponseDTO fromEntity(TemplateNuvem entity) {
        return new TemplateNuvemResponseDTO(
                entity.getId(), entity.getNome(), entity.getDescricao(),
                entity.getCategoria().getId(), entity.getAutor().getId(),
                entity.getFormato().getId(), entity.getPrecificacao().getId(),
                entity.getPrecificacao().getValorBase(), entity.getPrecificacao().getMoeda(),
                entity.getAtivo(), entity.getUrlAcesso(), entity.getPlataforma(),
                entity.getRequerContaPaga());
    }
}