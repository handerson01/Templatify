package br.unitins.tp1.dto;

import java.time.LocalDateTime;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ResultadoDaRecuperacaoDeSenha", description = "Resultado da solicitação de recuperação de senha.")
public record RecuperacaoSenhaResponseDTO(
        String mensagem,
        String tokenDev,
        LocalDateTime expiraEm) {
}
