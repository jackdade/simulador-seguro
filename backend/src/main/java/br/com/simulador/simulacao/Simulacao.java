package br.com.simulador.simulacao;

import br.com.simulador.produto.Produto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Simulacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 11)
    private String cpf;

    @Column(nullable = false)
    private LocalDate dataNascimento;

    @Column(nullable = false, length = 40)
    private String numeroContrato;

    @Column(nullable = false)
    private LocalDate fimContrato;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valorSegurado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Produto produto;

    @Column(nullable = false)
    private LocalDate dataSimulacao;

    @Column(nullable = false)
    private int meses;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal premioMensal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal premioTotal;

    protected Simulacao() {
    }

    Simulacao(SimulacaoRequest pedido, Produto produto, Premio premio, LocalDate hoje) {
        this.nome = pedido.nome().strip();
        this.cpf = pedido.cpf().replaceAll("\\D", "");
        this.dataNascimento = pedido.dataNascimento();
        this.numeroContrato = pedido.numeroContrato().strip();
        this.fimContrato = pedido.fimContrato();
        this.valorSegurado = pedido.valorSegurado();
        this.produto = produto;
        this.dataSimulacao = hoje;
        this.meses = premio.meses();
        this.premioMensal = premio.mensal();
        this.premioTotal = premio.total();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    /** O CPF completo não sai do servidor: ***.456.789-** */
    public String getCpfMascarado() {
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
    }

    public String getNumeroContrato() {
        return numeroContrato;
    }

    public LocalDate getFimContrato() {
        return fimContrato;
    }

    public BigDecimal getValorSegurado() {
        return valorSegurado;
    }

    public Produto getProduto() {
        return produto;
    }

    public LocalDate getDataSimulacao() {
        return dataSimulacao;
    }

    public int getMeses() {
        return meses;
    }

    public BigDecimal getPremioMensal() {
        return premioMensal;
    }

    public BigDecimal getPremioTotal() {
        return premioTotal;
    }
}
