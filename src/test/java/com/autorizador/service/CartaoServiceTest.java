package com.autorizador.service;

import com.autorizador.dto.cartao.CartaoRequestDTO;
import com.autorizador.dto.cartao.CartaoResponseDTO;
import com.autorizador.exception.ObjectAlreadyExistsException;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import org.hibernate.ObjectNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartaoServiceTest {

    @Mock
    private CartaoRepository repository;

    @Mock
    private PasswordEncoder encoder;

    @Captor
    private ArgumentCaptor<Cartao> cartaoCaptor;

    private CartaoService service;

    @BeforeEach
    void setUp() {
        service = new CartaoService(repository, encoder);
    }

    @Test
    void criarCartao_sucesso() {
        CartaoRequestDTO dto = new CartaoRequestDTO("1234567890123456", "1234");

        when(repository.existsByNumero(dto.numeroCartao())).thenReturn(false);
        when(encoder.encode(dto.senha())).thenReturn("encodedSenha");

        CartaoResponseDTO response = service.criarCartao(dto);

        assertNotNull(response);
        assertEquals(dto.numeroCartao(), response.numeroCartao());
        assertEquals(dto.senha(), response.senha());

        verify(repository, times(1)).save(cartaoCaptor.capture());
        Cartao saved = cartaoCaptor.getValue();
        assertEquals(dto.numeroCartao(), saved.getNumero());
        assertEquals("encodedSenha", saved.getSenha());
        assertEquals(new BigDecimal("500.00"), saved.getSaldo());
    }

    @Test
    void criarCartao_jaExiste() {
        CartaoRequestDTO dto = new CartaoRequestDTO("1234567890123456", "1234");

        when(repository.existsByNumero(dto.numeroCartao())).thenReturn(true);

        ObjectAlreadyExistsException ex = assertThrows(ObjectAlreadyExistsException.class, () -> service.criarCartao(dto));

        assertNotNull(ex.getCartaoResponse());
        assertEquals(dto.numeroCartao(), ex.getCartaoResponse().numeroCartao());
        assertEquals(dto.senha(), ex.getCartaoResponse().senha());

        verify(repository, never()).save(any());
    }

    @Test
    void getSaldoCartao_sucesso() {
        String numero = "1234567890123456";
        BigDecimal saldo = new BigDecimal("250.75");

        when(repository.existsByNumero(numero)).thenReturn(true);
        when(repository.getSaldoByNumero(numero)).thenReturn(Optional.of(saldo));

        BigDecimal resultado = service.getSaldoCartao(numero);

        assertEquals(saldo, resultado);
    }

    @Test
    void getSaldoCartao_naoEncontrado() {
        String numero = "0000000000000000";

        when(repository.existsByNumero(numero)).thenReturn(false);

        assertThrows(ObjectNotFoundException.class, () -> service.getSaldoCartao(numero));
    }
}

