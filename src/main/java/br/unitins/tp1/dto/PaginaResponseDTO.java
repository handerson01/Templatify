package br.unitins.tp1.dto;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ResultadoPaginado", description = "Resultado de uma consulta paginada.")
public record PaginaResponseDTO<T>(
        @Schema(description = "Itens da página atual.")
        List<T> conteudo,
        @Schema(description = "Número da página atual, começando em zero.", example = "0")
        int pagina,
        @Schema(description = "Quantidade máxima de itens solicitada para a página.", example = "20")
        int tamanho,
        @Schema(description = "Quantidade total de itens encontrados.", example = "42")
        long totalElementos,
        @Schema(description = "Quantidade total de páginas.", example = "3")
        int totalPaginas,
        @Schema(description = "Indica se esta é a primeira página.")
        boolean primeira,
        @Schema(description = "Indica se esta é a última página.")
        boolean ultima) {

    public PaginaResponseDTO {
        Objects.requireNonNull(conteudo, "conteudo");
        conteudo = List.copyOf(conteudo);
    }

    public static <T> PaginaResponseDTO<T> de(
            List<T> conteudo, int pagina, int tamanho, long totalElementos) {
        int totalPaginas = totalElementos == 0
                ? 0
                : (int) Math.ceil((double) totalElementos / tamanho);
        return new PaginaResponseDTO<>(
                conteudo,
                pagina,
                tamanho,
                totalElementos,
                totalPaginas,
                pagina == 0,
                totalPaginas == 0 || pagina >= totalPaginas - 1);
    }

    public <R> PaginaResponseDTO<R> mapear(Function<T, R> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return new PaginaResponseDTO<>(
                conteudo.stream().map(mapper).toList(),
                pagina,
                tamanho,
                totalElementos,
                totalPaginas,
                primeira,
                ultima);
    }
}
