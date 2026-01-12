package com.autorizador.controller;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.service.TransacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TransacaoController.class)
@WithMockUser(username = "user", roles = {"USER"})
class TransacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransacaoService transacaoService;

    @Test
    void realizarTransacao_sucesso_retorna200() throws Exception {
        doNothing().when(transacaoService).realizarTransacao(any(TransacaoRequestDTO.class));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCartao\":\"1234567890123456\",\"senhaCartao\":\"1234\",\"valor\":10.00}"))
                .andExpect(status().isOk());

        verify(transacaoService, times(1)).realizarTransacao(any(TransacaoRequestDTO.class));
    }

    @Test
    void realizarTransacao_cartaoInexistente_retorna422_comErro() throws Exception {
        doThrow(new TransacaoNaoAutorizadaException(ErroTransacao.CARTAO_INEXISTENTE))
                .when(transacaoService).realizarTransacao(any(TransacaoRequestDTO.class));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCartao\":\"0000000000000000\",\"senhaCartao\":\"1234\",\"valor\":10.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("\"CARTAO_INEXISTENTE\""));

        verify(transacaoService, times(1)).realizarTransacao(any(TransacaoRequestDTO.class));
    }

    @Test
    void realizarTransacao_payloadInvalido_retorna400() throws Exception {
        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCartao\":\"123\",\"senhaCartao\":\"12\",\"valor\":0}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transacaoService);
    }

    @Test
    void realizarTransacao_saldoInsuficiente_retorna422_comErro() throws Exception {
        doThrow(new TransacaoNaoAutorizadaException(ErroTransacao.SALDO_INSUFICIENTE))
                .when(transacaoService).realizarTransacao(any(TransacaoRequestDTO.class));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCartao\":\"1234567890123456\",\"senhaCartao\":\"1234\",\"valor\":9999.99}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("\"SALDO_INSUFICIENTE\""));

        verify(transacaoService, times(1)).realizarTransacao(any(TransacaoRequestDTO.class));
    }
}

