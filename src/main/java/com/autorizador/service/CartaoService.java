package com.autorizador.service;

import com.autorizador.dto.cartao.CartaoRequestDTO;
import com.autorizador.dto.cartao.CartaoResponseDTO;
import com.autorizador.enums.ErroTransacao;
import com.autorizador.exception.ObjectAlreadyExistsException;
import com.autorizador.exception.TransacaoNaoAutorizadaException;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.ObjectNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartaoService {

    private final CartaoRepository repository;
    private final PasswordEncoder encoder;
    private final Log logger = LogFactory.getLog(CartaoService.class); 
    
    public CartaoResponseDTO criarCartao(CartaoRequestDTO dto) {
        if (repository.existsByNumero(dto.numeroCartao())) {
            logger.warn("Tentativa de criar cartão já existente: " + dto.numeroCartao());
            
            CartaoResponseDTO response = new CartaoResponseDTO(dto.numeroCartao(), dto.senha());
            throw new ObjectAlreadyExistsException("Cartão ja existe", response);
        }
        
        Cartao cartao = Cartao.builder()
                .numero(dto.numeroCartao())
                .senha(encoder.encode(dto.senha()))
                .saldo(new BigDecimal("500.00"))
                .build();
        
        repository.save(cartao);
        
        return new CartaoResponseDTO(dto.numeroCartao(), dto.senha());
    }
    
    public BigDecimal getSaldoCartao(String numeroCartao) {
        if (!repository.existsByNumero(numeroCartao)) {
            logger.warn("Consulta de saldo para cartão inexistente: " + numeroCartao);
            throw new ObjectNotFoundException("Cartão não encontrado", Cartao.class);
        }
        
        return repository.getSaldoByNumero(numeroCartao).orElse(BigDecimal.ZERO);
    }
}
