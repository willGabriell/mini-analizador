package com.autorizador.validation;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(1)
@RequiredArgsConstructor
public class ValidadorSenha implements ValidadorTransacao {

    private final Log log = LogFactory.getLog(this.getClass());
    private final PasswordEncoder encoder;

    @Override
    public void validar(Cartao cartao, TransacaoRequestDTO dto) {
        Optional.of(encoder.matches(dto.senhaCartao(), cartao.getSenha()))
                .filter(Boolean::booleanValue)
                .orElseThrow(() -> {
                    log.warn("Transação negada - Senha inválida para cartão: " + dto.numeroCartao());
                    return new TransacaoNaoAutorizadaException(ErroTransacao.SENHA_INVALIDA);
                });
        
        log.info("Validação aprovada - Senha correta");
    }
}
