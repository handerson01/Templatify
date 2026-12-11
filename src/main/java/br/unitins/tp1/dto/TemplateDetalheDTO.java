package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.TemplateNuvem;
import br.unitins.tp1.util.TamanhoArquivoUtil;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DetalhesDoModelo", description = "Detalhes públicos de um modelo ativo, incluindo preço, imagens e tipo de entrega.")
public record TemplateDetalheDTO(
        Long id,
        String tipo,
        String nome,
        String descricao,
        String categoria,
        String autor,
        String formato,
        BigDecimal valorBase,
        String moeda,
        BigDecimal percentualDesconto,
        LocalDateTime inicioPromocao,
        LocalDateTime fimPromocao,
        List<ImagemResponseDTO> imagens,
        String plataforma,
        Boolean requerContaPaga,
        Long tamanhoBytes,
        BigDecimal tamanhoMb) {

    public static TemplateDetalheDTO fromEntity(Template entity) {
        String plataforma = null;
        Boolean requerContaPaga = null;
        Long tamanhoBytes = null;
        BigDecimal tamanhoMb = null;

        if (entity instanceof TemplateNuvem templateNuvem) {
            plataforma = templateNuvem.getPlataforma();
            requerContaPaga = templateNuvem.getRequerContaPaga();
        } else if (entity instanceof TemplateArquivo templateArquivo) {
            tamanhoBytes = templateArquivo.getTamanhoBytes();
            tamanhoMb = TamanhoArquivoUtil.paraMegabytes(tamanhoBytes);
        }

        return new TemplateDetalheDTO(
                entity.getId(),
                TemplateBuscaDTO.tipo(entity),
                entity.getNome(),
                entity.getDescricao(),
                entity.getCategoria().getNome(),
                entity.getAutor().getNome(),
                entity.getFormato().getNome(),
                entity.getPrecificacao().getValorBase(),
                entity.getPrecificacao().getMoeda(),
                entity.getPrecificacao().getPercentualDesconto(),
                entity.getPrecificacao().getInicioPromocao(),
                entity.getPrecificacao().getFimPromocao(),
                entity.getImagens().stream().map(ImagemResponseDTO::fromEntity).toList(),
                plataforma,
                requerContaPaga,
                tamanhoBytes,
                tamanhoMb);
    }
}
