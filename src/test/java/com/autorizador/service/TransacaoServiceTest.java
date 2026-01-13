package com.autorizador.service;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import com.autorizador.validation.ValidadorTransacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private CartaoRepository repository;

    @Mock
    private ValidadorTransacao validador1;

    @Mock
    private ValidadorTransacao validador2;

    @Captor
    private ArgumentCaptor<Cartao> cartaoCaptor;

    private TransacaoService service;

    @BeforeEach
    void setUp() {
        service = new TransacaoService(repository, List.of(validador1, validador2));
    }

    @Test
    void realizarTransacao_sucesso_debitaSaldo_eSalva() {
        TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", new BigDecimal("10.00"));
        Cartao cartao = Cartao.builder()
                .id(1)
                .numero(dto.numeroCartao())
                .senha("encoded")
                .saldo(new BigDecimal("100.00"))
                .build();
        
        when(repository.findByNumeroWithLock(dto.numeroCartao())).thenReturn(Optional.of(cartao));

        service.realizarTransacao(dto);

        verify(validador1, times(1)).validar(cartao, dto);
        verify(validador2, times(1)).validar(cartao, dto);

        verify(repository, times(1)).save(cartaoCaptor.capture());
        Cartao salvo = cartaoCaptor.getValue();
        assertEquals(new BigDecimal("90.00"), salvo.getSaldo());
    }

    @Test
    void realizarTransacao_cartaoInexistente_lancaExcecao422() {
        TransacaoRequestDTO dto = new TransacaoRequestDTO("0000000000000000", "1234", new BigDecimal("10.00"));

        TransacaoNaoAutorizadaException ex = assertThrows(TransacaoNaoAutorizadaException.class, () -> service.realizarTransacao(dto));
        assertEquals(ErroTransacao.CARTAO_INEXISTENTE, ex.getErro());

        verifyNoInteractions(validador1, validador2);
        verify(repository, never()).save(any());
    }

    @Test
    void realizarTransacao_saldoInsuficiente_lancaExcecao422() {
        TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", new BigDecimal("150.00"));
        
        Cartao cartao = Cartao.builder()
                .id(1)
                .numero(dto.numeroCartao())
                .senha("encoded")
                .saldo(new BigDecimal("100.00")) 
                .build();
        
        when(repository.findByNumeroWithLock(dto.numeroCartao())).thenReturn(Optional.of(cartao));
        
        doNothing().when(validador1).validar(cartao, dto);
        
        doThrow(new TransacaoNaoAutorizadaException(ErroTransacao.SALDO_INSUFICIENTE))
                .when(validador2).validar(cartao, dto);
        
        TransacaoNaoAutorizadaException ex = assertThrows(
                TransacaoNaoAutorizadaException.class,
                () -> service.realizarTransacao(dto)
        );
        
        assertEquals(ErroTransacao.SALDO_INSUFICIENTE, ex.getErro());
        verify(repository, never()).save(any());
        assertEquals(new BigDecimal("100.00"), cartao.getSaldo());
    }

    @Test
    void realizarTransacao_quandoValidadorFalha_naoSalva() {
        TransacaoRequestDTO dto = new TransacaoRequestDTO("1234567890123456", "1234", new BigDecimal("10.00"));
        Cartao cartao = Cartao.builder()
                .id(1)
                .numero(dto.numeroCartao())
                .senha("encoded")
                .saldo(new BigDecimal("100.00"))
                .build();
        
        when(repository.findByNumeroWithLock(dto.numeroCartao())).thenReturn(Optional.of(cartao));
        doThrow(new TransacaoNaoAutorizadaException(ErroTransacao.SENHA_INVALIDA))
                .when(validador1).validar(cartao, dto);

        TransacaoNaoAutorizadaException ex = assertThrows(TransacaoNaoAutorizadaException.class, () -> service.realizarTransacao(dto));
        assertEquals(ErroTransacao.SENHA_INVALIDA, ex.getErro());

        verify(validador2, never()).validar(any(), any());
        verify(repository, never()).save(any());
        assertEquals(new BigDecimal("100.00"), cartao.getSaldo());
    }
}

