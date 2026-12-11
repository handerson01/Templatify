package br.unitins.tp1.dto;

import br.unitins.tp1.model.Estado;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Estado", description = "Identificação e código oficial de um estado brasileiro.")
public record EstadoResponseDTO(
        Long id,
        Long codigoIbge,
        String nome,
        String sigla) {

    public static EstadoResponseDTO fromEntity(Estado estado) {
        return new EstadoResponseDTO(
                estado.getId(),
                estado.getCodigoIbge(),
                estado.getNome(),
                estado.getSigla());
    }
}
