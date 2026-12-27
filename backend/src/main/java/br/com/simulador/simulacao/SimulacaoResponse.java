package br.com.simulador.simulacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SimulacaoResponse(
        Long id,
        String nome,
        String cpf,
        String numeroContrato,
        LocalDate fimContrato,
        BigDecimal valorSegurado,
        String produto,
        LocalDate dataSimulacao,
        int meses,
        BigDecimal premioMensal,
        BigDecimal premioTotal) {

    static SimulacaoResponse de(Simulacao s) {
        return new SimulacaoResponse(s.getId(), s.getNome(), s.getCpfMascarado(), s.getNumeroContrato(),
                s.getFimContrato(), s.getValorSegurado(), s.getProduto().getNome(), s.getDataSimulacao(),
                s.getMeses(), s.getPremioMensal(), s.getPremioTotal());
    }
}
