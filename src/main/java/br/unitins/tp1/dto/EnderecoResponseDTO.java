package br.unitins.tp1.dto;

import br.unitins.tp1.model.Endereco;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Endereco", description = "Endereço cadastrado e identificação do município e do estado.")
public record EnderecoResponseDTO(
        Long id,
        Long idCliente,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cep,
        Long idMunicipio,
        String municipio,
        Long idEstado,
        String estado,
        String siglaEstado) {

    public static EnderecoResponseDTO fromEntity(Endereco endereco) {
        return new EnderecoResponseDTO(
                endereco.getId(),
                endereco.getCliente().getId(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCep(),
                endereco.getMunicipio().getId(),
                endereco.getMunicipio().getNome(),
                endereco.getMunicipio().getEstado().getId(),
                endereco.getMunicipio().getEstado().getNome(),
                endereco.getMunicipio().getEstado().getSigla());
    }
}
