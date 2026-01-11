package com.autorizador.repository;

import com.autorizador.model.Cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;

public interface CartaoRepository extends JpaRepository<Cartao, Integer> {
    boolean existsByNumero(String numero);
    
    @Query("SELECT c.saldo FROM Cartao c WHERE c.numero = :numeroCartao")
    Optional<BigDecimal> getSaldoByNumero(String numeroCartao);
    
    Optional<Cartao> findByNumero(String numeroCartao);
}
