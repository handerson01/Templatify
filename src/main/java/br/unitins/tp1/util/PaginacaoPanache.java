package br.unitins.tp1.util;

import br.unitins.tp1.dto.PaginaResponseDTO;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;

public final class PaginacaoPanache {

    private PaginacaoPanache() {
    }

    public static <T> PaginaResponseDTO<T> consultar(
            PanacheQuery<T> query, int pagina, int tamanho) {
        long totalElementos = query.count();
        return PaginaResponseDTO.de(
                query.page(Page.of(pagina, tamanho)).list(),
                pagina,
                tamanho,
                totalElementos);
    }
}
