package br.com.simulador.produto;

import br.com.simulador.erro.RegraDeNegocioException;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoRepository produtos;

    public ProdutoController(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return produtos.findAll(Sort.by("nome")).stream().map(ProdutoResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse cadastrar(@Valid @RequestBody ProdutoRequest pedido) {
        String nome = pedido.nome().strip();
        if (pedido.idadeMinima() > pedido.idadeMaxima()) {
            throw new RegraDeNegocioException("idadeMaxima", "A idade máxima deve ser maior ou igual à mínima.");
        }
        if (produtos.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("nome", "Já existe um produto com esse nome.");
        }
        return ProdutoResponse.de(produtos.save(new Produto(nome, pedido.idadeMinima(), pedido.idadeMaxima(),
                pedido.taxaPorMil(), pedido.premioMinimo())));
    }
}
