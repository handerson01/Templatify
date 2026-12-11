package br.unitins.tp1.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class TamanhoArquivoUtil {

    private static final BigDecimal BYTES_POR_MB = BigDecimal.valueOf(1_000_000);

    private TamanhoArquivoUtil() {
    }

    public static BigDecimal paraMegabytes(Long tamanhoBytes) {
        if (tamanhoBytes == null) {
            return null;
        }
        return BigDecimal.valueOf(tamanhoBytes)
                .divide(BYTES_POR_MB, 2, RoundingMode.HALF_UP);
    }
}
