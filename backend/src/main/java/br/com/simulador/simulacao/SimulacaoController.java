package br.com.simulador.simulacao;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulacoes")
public class SimulacaoController {

    private final SimulacaoService service;

    public SimulacaoController(SimulacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<SimulacaoResponse> ultimas() {
        return service.ultimas();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SimulacaoResponse simular(@Valid @RequestBody SimulacaoRequest pedido) {
        return service.simular(pedido);
    }
}
