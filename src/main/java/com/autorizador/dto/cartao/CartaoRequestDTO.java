package com.autorizador.dto.cartao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CartaoRequestDTO(
        @NotBlank(message = "O número do cartão é obrigatório")
        @Pattern(regexp = "^\\d{16}$", message = "O número do cartão deve conter exatamente 16 dígitos numéricos")
        String numeroCartao, 
        
        @NotBlank(message = "A senha é obrigatória")
        @Pattern(regexp = "^\\d{4}$", message = "A senha deve conter exatamente 4 dígitos numéricos")
        String senha
) { }
