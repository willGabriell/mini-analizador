package com.autorizador.controller;

import com.autorizador.dto.cartao.CartaoRequestDTO;
import com.autorizador.dto.cartao.CartaoResponseDTO;
import com.autorizador.exception.ObjectAlreadyExistsException;
import com.autorizador.model.Cartao;
import com.autorizador.service.CartaoService;
import org.hibernate.ObjectNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CartaoController.class)
@WithMockUser(username = "user", roles = {"USER"})
class CartaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartaoService cartaoService;

    @Test
    void criarCartao_sucesso() throws Exception {
        CartaoResponseDTO response = new CartaoResponseDTO("1234567890123456", "1234");

        when(cartaoService.criarCartao(any(CartaoRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/cartoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"numeroCartao\":\"1234567890123456\",\"senha\":\"1234\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCartao").value("1234567890123456"))
                .andExpect(jsonPath("$.senha").value("1234"));

        verify(cartaoService, times(1)).criarCartao(any(CartaoRequestDTO.class));
    }

    @Test
    void criarCartao_jaExiste_devolve422() throws Exception {
        CartaoResponseDTO existing = new CartaoResponseDTO("1234567890123456", "1234");
        when(cartaoService.criarCartao(any(CartaoRequestDTO.class)))
                .thenThrow(new ObjectAlreadyExistsException("Cartão ja existe", existing));

        mockMvc.perform(post("/cartoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"numeroCartao\":\"1234567890123456\",\"senha\":\"1234\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.numeroCartao").value("1234567890123456"))
                .andExpect(jsonPath("$.senha").value("1234"));

        verify(cartaoService, times(1)).criarCartao(any(CartaoRequestDTO.class));
    }

    @Test
    void getSaldoCartao_sucesso() throws Exception {
        when(cartaoService.getSaldoCartao("1234567890123456")).thenReturn(new BigDecimal("250.75"));

        mockMvc.perform(get("/cartoes/1234567890123456"))
                .andExpect(status().isOk())
                .andExpect(content().string("250.75"));

        verify(cartaoService, times(1)).getSaldoCartao("1234567890123456");
    }

    @Test
    void getSaldoCartao_naoEncontrado_devolve404() throws Exception {
        when(cartaoService.getSaldoCartao("0000000000000000"))
                .thenThrow(new ObjectNotFoundException("Cartão não encontrado", Cartao.class));

        mockMvc.perform(get("/cartoes/0000000000000000"))
                .andExpect(status().isNotFound());

        verify(cartaoService, times(1)).getSaldoCartao("0000000000000000");
    }
}

