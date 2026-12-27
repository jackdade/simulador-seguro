package br.com.simulador.simulacao;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SimulacaoRepository extends JpaRepository<Simulacao, Long> {

    /** Traz o produto na mesma consulta, para não ir ao banco uma vez por linha. */
    @EntityGraph(attributePaths = "produto")
    List<Simulacao> findTop50ByOrderByIdDesc();
}
