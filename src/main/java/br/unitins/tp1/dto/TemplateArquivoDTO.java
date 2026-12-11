package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "DadosDoModeloDeArquivo", description = "Dados para cadastrar ou atualizar um modelo entregue como arquivo.")
public record TemplateArquivoDTO(
    @Schema(description = "Nome do modelo.", example = "Modelo de currículo")
    @NotBlank(message = "O nome deve ser informado.")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres.")
    String nome,

    @Schema(description = "Descrição do modelo.")
    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    String descricao,

    @Schema(description = "Identificador da categoria.")
    @NotNull(message = "A categoria deve ser informada.")
    @Positive(message = "ID de categoria inválido.")
    Long idCategoria,

    @Schema(description = "Identificador do formato.")
    @NotNull(message = "O formato deve ser informado.")
    @Positive(message = "ID de formato inválido.")
    Long idFormato,

    @Schema(description = "Identificador da precificação.")
    @NotNull(message = "A precificação deve ser informada.")
    @Positive(message = "ID de precificação inválido.")
    Long idPrecificacao,

    @Schema(description = "Identificador do criador. Obrigatório para o administrador; para criadores, é definido pelo token.")
    Long idAutor,

    @Schema(description = "Indica se o modelo está ativo.")
    Boolean ativo,

    @Schema(description = "URL externa do arquivo de entrega.", example = "https://exemplo.com/modelo.zip")
    @NotBlank(message = "A URL do arquivo deve ser informada.")
    @Size(max = 1000, message = "A URL do arquivo deve ter no máximo 1000 caracteres.")
    String arquivoUrl,

    @Schema(description = "Tamanho declarado do arquivo, em bytes.", example = "2097152")
    @NotNull(message = "O tamanho do arquivo deve ser informado.")
    @Positive(message = "Tamanho de arquivo inválido.")
    Long tamanhoBytes,

    @Schema(description = "Hash SHA-256 hexadecimal do arquivo, com 64 caracteres.")
    @Size(max = 64, message = "O checksum SHA-256 deve ter 64 caracteres.")
    @Pattern(
        regexp = "(?i)^[0-9a-f]{64}$",
        message = "O checksum deve ser um SHA-256 hexadecimal de 64 caracteres.")
    String checksum
) {
}
