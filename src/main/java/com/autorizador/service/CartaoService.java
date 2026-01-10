package com.autorizador.service;

import com.autorizador.dto.cartao.CartaoRequestDTO;
import com.autorizador.dto.cartao.CartaoResponseDTO;
import com.autorizador.exception.ObjectAlreadyExistsException;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.ObjectNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartaoService {

    private final CartaoRepository repository;
    private final PasswordEncoder encoder;
    
    public CartaoResponseDTO criarCartao(CartaoRequestDTO dto) {
        if (repository.existsByNumero(dto.numeroCartao()))
            throw new ObjectAlreadyExistsException("Cartão ja existe");
        
        Cartao cartao = Cartao.builder()
                .numero(dto.numeroCartao())
                .senha(encoder.encode(dto.senha()))
                .saldo(new BigDecimal("500.00"))
                .build();
        
        repository.save(cartao);
        
        return new CartaoResponseDTO(dto.numeroCartao(), dto.senha());
    }
    
    public BigDecimal getSaldoCartao(String numeroCartao) {
        if (!repository.existsByNumero(numeroCartao))
            throw new ObjectNotFoundException("Cartão não encontrado", Cartao.class);
        
        return repository.getSaldoByNumero(numeroCartao).orElse(BigDecimal.ZERO);
    }
}
