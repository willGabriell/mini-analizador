package com.autorizador.controller;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.service.TransacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transacoes")
@RequiredArgsConstructor
public class TransacaoController {

    private final TransacaoService transacaoService;

    @PostMapping
    public ResponseEntity realizarTransacao(@Valid @RequestBody TransacaoRequestDTO dto) {
        transacaoService.realizarTransacao(dto);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
