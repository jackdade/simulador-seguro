package br.com.simulador.simulacao;

import br.com.simulador.erro.RegraDeNegocioException;
import br.com.simulador.produto.Produto;
import br.com.simulador.produto.ProdutoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SimulacaoService {

    static final int PRAZO_MAXIMO_MESES = 120;

    private final SimulacaoRepository simulacoes;
    private final ProdutoRepository produtos;
    private final Clock relogio;

    public SimulacaoService(SimulacaoRepository simulacoes, ProdutoRepository produtos, Clock relogio) {
        this.simulacoes = simulacoes;
        this.produtos = produtos;
        this.relogio = relogio;
    }

    public SimulacaoResponse simular(SimulacaoRequest pedido) {
        LocalDate hoje = LocalDate.now(relogio);
        Produto produto = produtos.findById(pedido.produtoId())
                .orElseThrow(() -> new RegraDeNegocioException("produtoId", "Este produto não existe mais."));

        validarIdade(pedido.dataNascimento(), produto, hoje);
        validarPrazo(pedido.fimContrato(), hoje);

        Premio premio = Premio.calcular(pedido.valorSegurado(), produto.getTaxaPorMil(), produto.getPremioMinimo(),
                hoje, pedido.fimContrato());
        return SimulacaoResponse.de(simulacoes.save(new Simulacao(pedido, produto, premio, hoje)));
    }

    public List<SimulacaoResponse> ultimas() {
        return simulacoes.findTop50ByOrderByIdDesc().stream().map(SimulacaoResponse::de).toList();
    }

    private static void validarIdade(LocalDate nascimento, Produto produto, LocalDate hoje) {
        if (nascimento.isAfter(hoje)) {
            throw new RegraDeNegocioException("dataNascimento", "A data de nascimento está no futuro.");
        }
        int idade = Period.between(nascimento, hoje).getYears();
        if (!produto.aceitaIdade(idade)) {
            throw new RegraDeNegocioException("dataNascimento",
                    "Este produto aceita de %d a %d anos. A idade informada é %d."
                            .formatted(produto.getIdadeMinima(), produto.getIdadeMaxima(), idade));
        }
    }

    private static void validarPrazo(LocalDate fimContrato, LocalDate hoje) {
        if (!fimContrato.isAfter(hoje)) {
            throw new RegraDeNegocioException("fimContrato", "O fim do contrato deve ser depois de hoje.");
        }
        // O mês atual também é cobrado, por isso o último mês aceito fica a 119 de distância.
        if (YearMonth.from(fimContrato).isAfter(YearMonth.from(hoje).plusMonths(PRAZO_MAXIMO_MESES - 1))) {
            throw new RegraDeNegocioException("fimContrato",
                    "O prazo máximo é de %d meses.".formatted(PRAZO_MAXIMO_MESES));
        }
    }
}
