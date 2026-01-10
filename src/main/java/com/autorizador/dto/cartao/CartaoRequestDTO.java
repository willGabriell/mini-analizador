package com.autorizador.dto.cartao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CartaoRequestDTO(
        @NotBlank(message = "O número do cartão é obrigatório")
        @Size(min = 16, max = 16, message = "O número do cartão deve ter 16 dígitos")
        String numeroCartao, 
        
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 4, max = 4, message = "A senha deve ter 4 dígitos")
        String senha
) { }
