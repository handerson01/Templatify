package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.ItemCompra;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.TemplateNuvem;
import br.unitins.tp1.util.TamanhoArquivoUtil;
import org.hibernate.Hibernate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ItemDaCompra", description = "Modelo comprado, preço praticado e dados de entrega.")
public record CompraItemResponseDTO(
        Long idTemplate,
        String tipo,
        String nomeTemplate,
        BigDecimal valorUnitario,
        String urlEntrega,
        Long tamanhoBytes,
        BigDecimal tamanhoMb,
        String plataforma,
        Boolean requerContaPaga) {

    public static CompraItemResponseDTO fromEntity(ItemCompra item) {
        Template template = Hibernate.unproxy(item.getTemplate(), Template.class);
        String urlEntrega = null;
        Long tamanhoBytes = null;
        BigDecimal tamanhoMb = null;
        String plataforma = null;
        Boolean requerContaPaga = null;

        if (template instanceof TemplateArquivo arquivo) {
            urlEntrega = arquivo.getArquivoUrl();
            tamanhoBytes = arquivo.getTamanhoBytes();
            tamanhoMb = TamanhoArquivoUtil.paraMegabytes(tamanhoBytes);
        } else if (template instanceof TemplateNuvem nuvem) {
            urlEntrega = nuvem.getUrlAcesso();
            plataforma = nuvem.getPlataforma();
            requerContaPaga = nuvem.getRequerContaPaga();
        }

        return new CompraItemResponseDTO(
                template.getId(),
                TemplateBuscaDTO.tipo(template),
                item.getNomeTemplate(),
                item.getValorUnitario(),
                urlEntrega,
                tamanhoBytes,
                tamanhoMb,
                plataforma,
                requerContaPaga);
    }
}
