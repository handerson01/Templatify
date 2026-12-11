package br.unitins.tp1.dto;

import br.unitins.tp1.model.StatusConta;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SolicitacaoDeCriador", description = "Conta e situação de uma solicitação de cadastro de criador.")
public record SolicitacaoCriadorResponseDTO(
        Long usuarioId,
        String login,
        String nome,
        StatusConta status) {
}
