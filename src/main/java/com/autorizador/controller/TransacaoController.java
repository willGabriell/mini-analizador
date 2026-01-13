package com.autorizador.controller;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Transações", description = "Operações de autorização de transações")
public class TransacaoController {

    private final TransacaoService transacaoService;

    @PostMapping
    @Operation(
            summary = "Realizar transação",
            description = "Processa uma transação. Em caso de falha de autorização, retorna 422 com o motivo."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transação autorizada", content = @Content),
            @ApiResponse(responseCode = "400", description = "Requisição inválida (validação)", content = @Content),
            @ApiResponse(responseCode = "422", description = "Transação não autorizada", content = @Content)
    })
    public ResponseEntity<Void> realizarTransacao(@Valid @RequestBody TransacaoRequestDTO dto) {
        transacaoService.realizarTransacao(dto);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
