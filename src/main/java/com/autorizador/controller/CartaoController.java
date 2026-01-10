package com.autorizador.controller;

import com.autorizador.dto.cartao.CartaoRequestDTO;
import com.autorizador.dto.cartao.CartaoResponseDTO;
import com.autorizador.service.CartaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/cartoes")
@RequiredArgsConstructor
public class CartaoController {

    private final CartaoService cartaoService;

    @PostMapping
    public ResponseEntity<CartaoResponseDTO> criarCartao(@Valid @RequestBody CartaoRequestDTO dto) {
        CartaoResponseDTO resposta = cartaoService.criarCartao(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
    
    @GetMapping("/{numeroCartao}")
    public ResponseEntity<BigDecimal> getSaldoCartao(@PathVariable String numeroCartao) {
        BigDecimal saldo = cartaoService.getSaldoCartao(numeroCartao);
        return ResponseEntity.status(HttpStatus.OK).body(saldo);
    }
}
