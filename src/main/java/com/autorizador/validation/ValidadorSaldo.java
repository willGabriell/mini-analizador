package com.autorizador.validation;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(2)
@RequiredArgsConstructor
public class ValidadorSaldo implements ValidadorTransacao {

    private final Log log = LogFactory.getLog(this.getClass());

    @Override
    public void validar(Cartao cartao, TransacaoRequestDTO dto) {
        Optional.of(cartao.getSaldo().compareTo(dto.valor()))
                .filter(comparacao -> comparacao >= 0)
                .orElseThrow(() -> {
                    log.warn("Transação negada - Saldo insuficiente para cartão: " + dto.numeroCartao());
                    return new TransacaoNaoAutorizadaException(ErroTransacao.SALDO_INSUFICIENTE);
                });
        
        log.info("Validação aprovada - Saldo suficiente");
    }
}
