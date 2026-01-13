package com.autorizador.controller;

import com.autorizador.dto.cartao.CartaoRequestDTO;
import com.autorizador.dto.cartao.CartaoResponseDTO;
import com.autorizador.service.CartaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Cartões", description = "Operações de criação de cartão e consulta de saldo")
public class CartaoController {

    private final CartaoService cartaoService;

    @PostMapping
    @Operation(
            summary = "Criar cartão",
            description = "Cria um novo cartão. Em caso de cartão já existente, retorna 422 com os dados do cartão existente."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cartão criado", content = @Content(schema = @Schema(implementation = CartaoResponseDTO.class))),
            @ApiResponse(responseCode = "422", description = "Cartão já existe", content = @Content(schema = @Schema(implementation = CartaoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Erro de autenticação", content = @Content)
    })
    public ResponseEntity<CartaoResponseDTO> criarCartao(@Valid @RequestBody CartaoRequestDTO dto) {
        CartaoResponseDTO resposta = cartaoService.criarCartao(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/{numeroCartao}")
    @Operation(
            summary = "Consultar saldo",
            description = "Retorna o saldo do cartão pelo número."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Saldo retornado", content = @Content(schema = @Schema(implementation = BigDecimal.class))),
            @ApiResponse(responseCode = "404", description = "Cartão não encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "Erro de autenticação", content = @Content)
    })
    public ResponseEntity<BigDecimal> getSaldoCartao(@PathVariable String numeroCartao) {
        BigDecimal saldo = cartaoService.getSaldoCartao(numeroCartao);
        return ResponseEntity.status(HttpStatus.OK).body(saldo);
    }
}
