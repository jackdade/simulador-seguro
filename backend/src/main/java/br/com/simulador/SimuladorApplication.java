package br.com.simulador;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SimuladorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimuladorApplication.class, args);
    }

    /** O relógio é injetado para os testes poderem fixar a data de hoje. */
    @Bean
    Clock relogio() {
        return Clock.system(java.time.ZoneId.of("America/Sao_Paulo"));
    }
}
