package com.autorizador.validation;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.model.Cartao;

public interface ValidadorTransacao {
    void validar(Cartao cartao, TransacaoRequestDTO dto);
}
