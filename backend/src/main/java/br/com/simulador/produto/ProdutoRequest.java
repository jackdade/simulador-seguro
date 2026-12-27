package br.com.simulador.produto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank(message = "Informe o nome do produto.")
        @Size(max = 80, message = "Use até 80 caracteres.")
        String nome,

        @NotNull(message = "Informe a idade mínima.")
        @Min(value = 0, message = "A idade não pode ser negativa.")
        Integer idadeMinima,

        @NotNull(message = "Informe a idade máxima.")
        @Max(value = 120, message = "Use uma idade de até 120 anos.")
        Integer idadeMaxima,

        @NotNull(message = "Informe a taxa.")
        @Positive(message = "A taxa deve ser maior que zero.")
        @Digits(integer = 4, fraction = 4, message = "Use até 4 casas decimais.")
        BigDecimal taxaPorMil,

        @NotNull(message = "Informe o prêmio mínimo.")
        @PositiveOrZero(message = "O prêmio mínimo não pode ser negativo.")
        @Digits(integer = 9, fraction = 2, message = "Use até 2 casas decimais.")
        BigDecimal premioMinimo) {
}
