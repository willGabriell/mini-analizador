package com.autorizador.validation;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidadorSenhaTest {

@Mock
private PasswordEncoder encoder;

private ValidadorSenha validador;

@BeforeEach
void setUp() {
    validador = new ValidadorSenha(encoder);
}

@Test
void validar_senhaCorreta_naoLancaExcecao() {
    Cartao cartao = Cartao.builder()
            .numero("1234567890123456")
            .senha("encodedPassword")
            .build();
    
    TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", BigDecimal.TEN);
    
    when(encoder.matches("1234", "encodedPassword")).thenReturn(true);
    
    assertDoesNotThrow(() -> validador.validar(cartao, dto));
}

@Test
void validar_senhaIncorreta_lancaExcecao() {
    Cartao cartao = Cartao.builder()
            .numero("1234567890123456")
            .senha("encodedPassword")
            .build();
    
    TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "9999", BigDecimal.TEN);
    
    when(encoder.matches("9999", "encodedPassword")).thenReturn(false);
    
    TransacaoNaoAutorizadaException ex = assertThrows(
            TransacaoNaoAutorizadaException.class,
            () -> validador.validar(cartao, dto)
    );
    
    assertEquals(ErroTransacao.SENHA_INVALIDA, ex.getErro());
}
}
