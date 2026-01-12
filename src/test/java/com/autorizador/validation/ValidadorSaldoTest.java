package com.autorizador.validation;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorSaldoTest {

private ValidadorSaldo validador;

@BeforeEach
void setUp() {
    validador = new ValidadorSaldo();
}

@Test
void validar_saldoSuficiente_naoLancaExcecao() {
    Cartao cartao = Cartao.builder()
            .saldo(new BigDecimal("100.00"))
            .build();
    
    TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", new BigDecimal("50.00"));
    
    assertDoesNotThrow(() -> validador.validar(cartao, dto));
}

@Test
void validar_saldoExato_naoLancaExcecao() {
    Cartao cartao = Cartao.builder()
            .saldo(new BigDecimal("100.00"))
            .build();
    
    TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", new BigDecimal("100.00"));
    
    assertDoesNotThrow(() -> validador.validar(cartao, dto));
}

@Test
void validar_saldoInsuficiente_lancaExcecao() {
    Cartao cartao = Cartao.builder()
            .saldo(new BigDecimal("50.00"))
            .build();
    
    TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", new BigDecimal("100.00"));
    
    TransacaoNaoAutorizadaException ex = assertThrows(
            TransacaoNaoAutorizadaException.class,
            () -> validador.validar(cartao, dto)
    );
    
    assertEquals(ErroTransacao.SALDO_INSUFICIENTE, ex.getErro());
}
}
