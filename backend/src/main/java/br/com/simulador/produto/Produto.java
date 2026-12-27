package br.com.simulador.produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(nullable = false)
    private int idadeMinima;

    @Column(nullable = false)
    private int idadeMaxima;

    /** Reais cobrados por mês para cada R$ 1.000,00 segurados. */
    @Column(nullable = false, precision = 8, scale = 4)
    private BigDecimal taxaPorMil;

    @Column(nullable = false, precision = 11, scale = 2)
    private BigDecimal premioMinimo;

    protected Produto() {
    }

    public Produto(String nome, int idadeMinima, int idadeMaxima, BigDecimal taxaPorMil, BigDecimal premioMinimo) {
        this.nome = nome;
        this.idadeMinima = idadeMinima;
        this.idadeMaxima = idadeMaxima;
        this.taxaPorMil = taxaPorMil;
        this.premioMinimo = premioMinimo;
    }

    public boolean aceitaIdade(int idade) {
        return idade >= idadeMinima && idade <= idadeMaxima;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getIdadeMinima() {
        return idadeMinima;
    }

    public int getIdadeMaxima() {
        return idadeMaxima;
    }

    public BigDecimal getTaxaPorMil() {
        return taxaPorMil;
    }

    public BigDecimal getPremioMinimo() {
        return premioMinimo;
    }
}
