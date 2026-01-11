package com.autorizador.exception;

import com.autorizador.enums.ErroTransacao;

public class TransacaoNaoAutorizadaException extends RuntimeException {
    
    private final ErroTransacao erro;

    public TransacaoNaoAutorizadaException(ErroTransacao erro) {
        super("Transação não autorizada: " + erro.name());
        this.erro = erro;
    }
    
    public ErroTransacao getErro() {
        return erro;
    }

}
