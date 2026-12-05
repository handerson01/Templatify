package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.unitins.tp1.model.Precificacao;

public record PrecificacaoOpcaoDTO(
        Long id,
        BigDecimal valorBase,
        String moeda,
        BigDecimal percentualDesconto,
        LocalDateTime inicioPromocao,
        LocalDateTime fimPromocao) {

    public static PrecificacaoOpcaoDTO fromEntity(Precificacao precificacao) {
        return new PrecificacaoOpcaoDTO(
                precificacao.getId(),
                precificacao.getValorBase(),
                precificacao.getMoeda(),
                precificacao.getPercentualDesconto(),
                precificacao.getInicioPromocao(),
                precificacao.getFimPromocao());
    }
}
