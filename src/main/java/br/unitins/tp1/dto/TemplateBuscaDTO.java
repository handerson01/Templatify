package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.TemplateNuvem;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ModeloNoCatalogo", description = "Informações públicas de um modelo ativo exibido na vitrine.")
public record TemplateBuscaDTO(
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
        List<String> imagens) {

    public static TemplateBuscaDTO fromEntity(Template entity) {
        return new TemplateBuscaDTO(
                entity.getId(),
                tipo(entity),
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
                entity.getImagens().stream().map(imagem -> imagem.getUrl()).toList());
    }

    static String tipo(Template entity) {
        if (entity instanceof TemplateNuvem) {
            return "NUVEM";
        }
        if (entity instanceof TemplateArquivo) {
            return "ARQUIVO";
        }
        return "TEMPLATE";
    }
}
