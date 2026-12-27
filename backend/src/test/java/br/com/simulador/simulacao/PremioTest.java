package br.com.simulador.simulacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PremioTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 3, 15);

    @Test
    void multiplicaOValorMensalPelosMesesCobertos() {
        Premio premio = calcular("50000", "0.35", "50", LocalDate.of(2028, 2, 28));

        assertThat(premio.meses()).isEqualTo(24);
        assertThat(premio.mensal()).isEqualByComparingTo("17.50");
        assertThat(premio.total()).isEqualByComparingTo("420.00");
    }

    @Test
    void contaOMesInteiroQuandoOContratoAcabaNoMesmoMes() {
        assertThat(calcular("50000", "0.35", "0", LocalDate.of(2026, 3, 16)).meses()).isEqualTo(1);
    }

    @Test
    void cobraOPremioMinimoQuandoOCalculoFicaAbaixoDele() {
        assertThat(calcular("1000", "0.35", "50", LocalDate.of(2026, 12, 1)).total()).isEqualByComparingTo("50.00");
    }

    @Test
    void arredondaAParcelaAntesDeMultiplicar() {
        // 333,00 x 0,35 / 1000 = 0,11655, que vira 0,12 por mês
        Premio premio = calcular("333", "0.35", "0", LocalDate.of(2026, 12, 1));

        assertThat(premio.mensal()).isEqualByComparingTo("0.12");
        assertThat(premio.total()).isEqualByComparingTo("1.20");
    }

    private static Premio calcular(String valor, String taxa, String minimo, LocalDate fim) {
        return Premio.calcular(new BigDecimal(valor), new BigDecimal(taxa), new BigDecimal(minimo), HOJE, fim);
    }
}
