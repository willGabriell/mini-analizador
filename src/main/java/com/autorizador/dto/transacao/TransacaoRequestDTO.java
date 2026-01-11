package com.autorizador.dto.transacao;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record TransacaoRequestDTO(
        @NotBlank(message = "O número do cartão é obrigatório")
        @Pattern(regexp = "^\\d{16}$", message = "O número do cartão deve conter exatamente 16 dígitos numéricos")
        String numeroCartao,
        
        @NotBlank(message = "A senha do cartão é obrigatória")
        @Pattern(regexp = "^\\d{4}$", message = "A senha deve conter exatamente 4 dígitos numéricos")
        String senhaCartao,
        
        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal valor) {
}
