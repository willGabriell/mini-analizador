package com.autorizador.service;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import com.autorizador.validation.ValidadorTransacao;
import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final Log log = LogFactory.getLog(this.getClass());
    
    private final CartaoRepository repository;
    private final List<ValidadorTransacao> validadores;

    public void realizarTransacao(TransacaoRequestDTO dto) {
        log.info("Iniciando transação para cartão: " + dto.numeroCartao());
        Cartao cartao = validarCartao(dto.numeroCartao());
        
        validadores.forEach(validador -> validador.validar(cartao, dto));
        
        BigDecimal novoSaldo = cartao.getSaldo().subtract(dto.valor());
        cartao.setSaldo(novoSaldo);
        repository.save(cartao);
        
        log.info("Transação aprovada - Novo saldo para cartão " + dto.numeroCartao() + ": " + novoSaldo);
    }
    
    private Cartao validarCartao(String numeroCartao) throws TransacaoNaoAutorizadaException {
        Cartao cartao = repository.findByNumero(numeroCartao)
                .orElseThrow(() -> {
                    log.warn("Transação negada - Cartão inexistente: " + numeroCartao);
                    return new TransacaoNaoAutorizadaException(ErroTransacao.CARTAO_INEXISTENTE);
                });
        
        log.info("Validação aprovada - Cartão validado");
        return cartao;
    }
}
