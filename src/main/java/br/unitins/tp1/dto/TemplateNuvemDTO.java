package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.hibernate.validator.constraints.URL;

@Schema(name = "DadosDoModeloNaNuvem", description = "Dados para cadastrar ou atualizar um modelo hospedado em uma plataforma de nuvem.")
public record TemplateNuvemDTO(
        @NotBlank @Size(min = 2, max = 100) String nome,
        @Size(max = 1000) String descricao,
        @NotNull @Positive Long idCategoria,
        @Schema(description = "ID do criador, obrigatório para o administrador. Criadores podem omitir este campo; se informado, é ignorado e o autor é definido pelo token.")
        Long idAutor,
        @NotNull @Positive Long idFormato,
        @NotNull @Positive Long idPrecificacao,
        Boolean ativo,
        @NotBlank @Size(max = 1000) @URL(regexp = "https?://.*") String urlAcesso,
        @NotBlank @Size(max = 100) String plataforma,
        @NotNull Boolean requerContaPaga) {
}