package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.util.TamanhoArquivoUtil;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ModeloDeArquivo", description = "Representação de um modelo disponibilizado como arquivo.")
public record TemplateArquivoResponseDTO(
    long id,
    String nome,
    String descricao,
    Long idCategoria,
    Long idFormato,
    Long idPrecificacao,
    Long idAutor,
    Boolean ativo,
    String arquivoUrl,
    Long tamanhoBytes,
    BigDecimal tamanhoMb,
    String checksum
) {
    public static TemplateArquivoResponseDTO fromEntity(TemplateArquivo entity) {
        Long tamanhoBytes = entity.getTamanhoBytes();
        return new TemplateArquivoResponseDTO(
            entity.getId(),
            entity.getNome(),
            entity.getDescricao(),
            entity.getCategoria().getId(),
            entity.getFormato().getId(),
            entity.getPrecificacao().getId(),
            entity.getAutor().getId(),
            entity.getAtivo(),
            entity.getArquivoUrl(),
            tamanhoBytes,
            TamanhoArquivoUtil.paraMegabytes(tamanhoBytes),
            entity.getChecksum()
        );
    }
}