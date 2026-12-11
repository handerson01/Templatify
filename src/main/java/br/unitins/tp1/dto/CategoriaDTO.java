package br.unitins.tp1.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDaCategoria", description = "Nome, descrição e situação de uma categoria.")
public record CategoriaDTO(
    String nome,
    String descricao,
    Boolean ativa
) {}