package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDoFormato", description = "Dados usados para criar ou atualizar um formato de arquivo.")
public record FormatoDTO(
        @Schema(description = "Nome do formato.", example = "Canva")
        @NotBlank @Size(max = 80) String nome,
        @Schema(description = "Extensão associada ao formato.", example = "canva")
        @NotBlank @Size(max = 20) String extensao) {
}