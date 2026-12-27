package br.com.simulador.simulacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/** Resultado do cálculo: quantos meses são cobertos, quanto custa cada um e o total. */
public record Premio(int meses, BigDecimal mensal, BigDecimal total) {

    /**
     * O mês da contratação e o mês do fim do contrato contam inteiros.
     * O valor mensal é arredondado antes de multiplicar, como em uma parcela cobrada de verdade.
     */
    public static Premio calcular(BigDecimal valorSegurado, BigDecimal taxaPorMil, BigDecimal minimo,
            LocalDate hoje, LocalDate fimContrato) {
        int meses = Math.toIntExact(ChronoUnit.MONTHS.between(YearMonth.from(hoje), YearMonth.from(fimContrato))) + 1;
        BigDecimal mensal = valorSegurado.multiply(taxaPorMil)
                .divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
        BigDecimal total = mensal.multiply(BigDecimal.valueOf(meses)).max(minimo);
        return new Premio(meses, mensal, total);
    }
}
