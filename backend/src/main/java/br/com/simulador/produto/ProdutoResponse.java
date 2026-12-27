package br.com.simulador.produto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id, String nome, int idadeMinima, int idadeMaxima, BigDecimal taxaPorMil, BigDecimal premioMinimo) {

    static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(produto.getId(), produto.getNome(), produto.getIdadeMinima(),
                produto.getIdadeMaxima(), produto.getTaxaPorMil(), produto.getPremioMinimo());
    }
}
