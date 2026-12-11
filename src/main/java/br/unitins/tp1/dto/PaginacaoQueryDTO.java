package br.unitins.tp1.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Opções comuns de paginação. A numeração das páginas começa em zero.")
public class PaginacaoQueryDTO {

    public static final int TAMANHO_PADRAO = 20;
    public static final int TAMANHO_MAXIMO = 100;

    @Parameter(name = "pagina", description = "Número da página, começando em zero. O valor padrão é 0.", example = "0")
    @QueryParam("pagina")
    @Min(value = 0, message = "A página deve ser igual ou maior que zero.")
    private Integer paginaSolicitada;

    @Parameter(hidden = true)
    @QueryParam("page")
    @Min(value = 0, message = "A página deve ser igual ou maior que zero.")
    private Integer paginaLegada;

    @Parameter(name = "tamanho", description = "Quantidade de itens por página. O padrão é 20; o máximo é 100.", example = "20")
    @QueryParam("tamanho")
    @Min(value = 1, message = "O tamanho da página deve ser pelo menos 1.")
    @Max(value = TAMANHO_MAXIMO, message = "O tamanho máximo da página é 100.")
    private Integer tamanhoSolicitado;

    @Parameter(hidden = true)
    @QueryParam("size")
    @Min(value = 1, message = "O tamanho da página deve ser pelo menos 1.")
    @Max(value = TAMANHO_MAXIMO, message = "O tamanho máximo da página é 100.")
    private Integer tamanhoLegado;

    public int pagina() {
        if (paginaSolicitada != null) {
            return paginaSolicitada;
        }
        return paginaLegada == null ? 0 : paginaLegada;
    }

    public int tamanho() {
        if (tamanhoSolicitado != null) {
            return tamanhoSolicitado;
        }
        return tamanhoLegado == null ? TAMANHO_PADRAO : tamanhoLegado;
    }
}
