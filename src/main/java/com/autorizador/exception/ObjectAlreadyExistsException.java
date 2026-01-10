package com.autorizador.exception;

import com.autorizador.dto.cartao.CartaoResponseDTO;

/*
 * Exceção lançada quando uma tentativa de criar um objeto que já existe é feita.
 */
public class ObjectAlreadyExistsException extends RuntimeException {

    private final CartaoResponseDTO cartaoResponse;
    
    public ObjectAlreadyExistsException(String message, CartaoResponseDTO cartaoResponse) {
        super(message);
        this.cartaoResponse = cartaoResponse;
    }
    
    public CartaoResponseDTO getCartaoResponse() {
        return cartaoResponse;
    }
}
