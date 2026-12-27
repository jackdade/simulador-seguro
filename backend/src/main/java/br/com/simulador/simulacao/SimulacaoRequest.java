package br.com.simulador.simulacao;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.validator.constraints.br.CPF;

public record SimulacaoRequest(
        @NotNull(message = "Escolha um produto.")
        Long produtoId,

        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "Use até 120 caracteres.")
        String nome,

        @NotBlank(message = "Informe o CPF.")
        @CPF(message = "Este CPF não é válido.")
        String cpf,

        @NotNull(message = "Informe a data de nascimento.")
        LocalDate dataNascimento,

        @NotBlank(message = "Informe o número do contrato.")
        @Size(max = 40, message = "Use até 40 caracteres.")
        String numeroContrato,

        @NotNull(message = "Informe o fim do contrato.")
        LocalDate fimContrato,

        @NotNull(message = "Informe o valor do empréstimo.")
        @Positive(message = "O valor deve ser maior que zero.")
        @Digits(integer = 12, fraction = 2, message = "Use até 2 casas decimais.")
        BigDecimal valorSegurado) {
}
