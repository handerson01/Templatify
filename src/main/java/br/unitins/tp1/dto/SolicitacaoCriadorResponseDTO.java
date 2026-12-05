package br.unitins.tp1.dto;

import br.unitins.tp1.model.StatusConta;

public record SolicitacaoCriadorResponseDTO(
        Long usuarioId,
        String login,
        String nome,
        StatusConta status) {
}
