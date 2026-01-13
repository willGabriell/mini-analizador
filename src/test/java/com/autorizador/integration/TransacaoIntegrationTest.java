package com.autorizador.integration;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import com.autorizador.service.TransacaoService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class TransacaoIntegrationTest {

    @Autowired
    private TransacaoService transacaoService;
    
    @Autowired
    private CartaoRepository cartaoRepository;
    
    @Autowired
    private PasswordEncoder encoder;

    private static final String NUMERO_CARTAO = "1234567890123456";
    private static final String SENHA = "1234";
    
    @BeforeEach
    void setUp() {
        cartaoRepository.deleteAll();
        cartaoRepository.flush();
        
        Cartao cartao = Cartao.builder()
                .numero(NUMERO_CARTAO)
                .senha(encoder.encode(SENHA))
                .saldo(new BigDecimal("500.00"))
                .build();
        
        cartaoRepository.save(cartao);
    }
    
    @Test
    void deveRealizarMultiplasTransacoesAteEsgotarSaldo() {
        for (int i = 0; i < 50; i++) {
            TransacaoRequestDTO dto = new TransacaoRequestDTO(
                    "1234567890123456",
                    "1234",
                    new BigDecimal("10.00")
            );
            transacaoService.realizarTransacao(dto);
        }
        
        Cartao atualizado = cartaoRepository.findByNumeroWithLock("1234567890123456").get();
        assertEquals(new BigDecimal("0.00"), atualizado.getSaldo());
        
        TransacaoRequestDTO dto = new TransacaoRequestDTO(
                "1234567890123456",
                "1234",
                new BigDecimal("10.00")
        );
        
        TransacaoNaoAutorizadaException ex = assertThrows(
                TransacaoNaoAutorizadaException.class,
                () -> transacaoService.realizarTransacao(dto)
        );
        
        assertEquals(ErroTransacao.SALDO_INSUFICIENTE, ex.getErro());
    }
}
