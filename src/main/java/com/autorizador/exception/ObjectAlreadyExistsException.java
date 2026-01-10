package com.autorizador.exception;

/*
 * Exceção lançada quando uma tentativa de criar um objeto que já existe é feita.
 */
public class ObjectAlreadyExistsException extends RuntimeException {
    public ObjectAlreadyExistsException(String message) {
        super(message);
    }
}
