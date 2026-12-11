package br.unitins.tp1.dto;

import br.unitins.tp1.model.Municipio;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Municipio", description = "Identificação e código oficial de um município brasileiro.")
public record MunicipioResponseDTO(
        Long id,
        Long codigoIbge,
        String nome,
        Long idEstado,
        String estado,
        String siglaEstado) {

    public static MunicipioResponseDTO fromEntity(Municipio municipio) {
        return new MunicipioResponseDTO(
                municipio.getId(),
                municipio.getCodigoIbge(),
                municipio.getNome(),
                municipio.getEstado().getId(),
                municipio.getEstado().getNome(),
                municipio.getEstado().getSigla());
    }
}
