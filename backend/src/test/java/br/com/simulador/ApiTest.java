package br.com.simulador;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class ApiTest {

    @TestConfiguration
    static class HojeFixo {
        @Bean
        @Primary
        Clock relogioFixo() {
            return Clock.fixed(Instant.parse("2026-03-15T12:00:00Z"), ZoneOffset.UTC);
        }
    }

    private static final String CPF_VALIDO = "529.982.247-25";

    @Autowired
    private MockMvc api;

    @Test
    void simulaGravaEListaSemMostrarOCpfCompleto() throws Exception {
        simular(CPF_VALIDO, "1990-05-10", "2028-02-28", "50000.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.produto").value("Prestamista Essencial"))
                .andExpect(jsonPath("$.meses").value(24))
                .andExpect(jsonPath("$.premioMensal").value(17.5))
                .andExpect(jsonPath("$.premioTotal").value(420.0));

        api.perform(get("/api/simulacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].cpf").value("***.982.247-**"))
                .andExpect(content().string(not(containsString("52998224725"))));
    }

    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource({
            "cpf, 111.111.111-11, 400",
            "cpf, 529.982.247-26, 400",
            "valorSegurado, 0, 400",
            "valorSegurado, 10.999, 400",
            "dataNascimento, 2008-03-16, 422",
            "dataNascimento, 1960-03-15, 422",
            "dataNascimento, 2030-01-01, 422",
            "fimContrato, 2026-03-15, 422",
            "fimContrato, 2036-04-01, 422"
    })
    void recusaCampoForaDaRegra(String campo, String valor, int statusEsperado) throws Exception {
        simular(campo.equals("cpf") ? valor : CPF_VALIDO,
                campo.equals("dataNascimento") ? valor : "1990-05-10",
                campo.equals("fimContrato") ? valor : "2028-02-28",
                campo.equals("valorSegurado") ? valor : "50000.00")
                .andExpect(status().is(statusEsperado))
                .andExpect(jsonPath("$.campos." + campo).isNotEmpty());

        api.perform(get("/api/simulacoes")).andExpect(jsonPath("$", hasSize(0)));
    }

    @ParameterizedTest(name = "nascimento {0}, fim {1}")
    @CsvSource({"2008-03-15, 2028-02-28", "1960-03-16, 2028-02-28", "1990-05-10, 2036-03-31"})
    void aceitaOsLimitesDeIdadeEPrazo(String nascimento, String fim) throws Exception {
        simular(CPF_VALIDO, nascimento, fim, "50000.00").andExpect(status().isCreated());
    }

    @Test
    void explicaQuandoOProdutoNaoExiste() throws Exception {
        enviar("/api/simulacoes", corpo(999, CPF_VALIDO, "1990-05-10", "2028-02-28", "50000.00"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.campos.produtoId").isNotEmpty());
    }

    @Test
    void recusaDataMalEscritaSemErroInterno() throws Exception {
        simular(CPF_VALIDO, "10/05/1990", "2028-02-28", "50000.00").andExpect(status().isBadRequest());
    }

    @Test
    void cadastraProdutoComPremioMinimoERecusaNomeRepetido() throws Exception {
        String produto = """
                {"nome": "Prestamista Jovem", "idadeMinima": 18, "idadeMaxima": 30,
                 "taxaPorMil": 0.2, "premioMinimo": 35.00}""";

        enviar("/api/produtos", produto)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.premioMinimo").value(35.0));
        enviar("/api/produtos", produto.replace("Prestamista Jovem", "PRESTAMISTA JOVEM"))
                .andExpect(status().isUnprocessableEntity());

        api.perform(get("/api/produtos")).andExpect(jsonPath("$[*].nome", hasItem("Prestamista Jovem")));
    }

    private ResultActions simular(String cpf, String nascimento, String fim, String valor) throws Exception {
        return enviar("/api/simulacoes", corpo(1, cpf, nascimento, fim, valor));
    }

    private ResultActions enviar(String caminho, String json) throws Exception {
        return api.perform(post(caminho).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String corpo(long produtoId, String cpf, String nascimento, String fim, String valor) {
        return """
                {"produtoId": %d, "nome": "Ana Souza", "cpf": "%s", "dataNascimento": "%s",
                 "numeroContrato": "CT-1", "fimContrato": "%s", "valorSegurado": %s}"""
                .formatted(produtoId, cpf, nascimento, fim, valor);
    }
}
