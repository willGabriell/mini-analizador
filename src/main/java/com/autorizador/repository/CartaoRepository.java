package com.autorizador.repository;

import com.autorizador.model.Cartao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface CartaoRepository extends JpaRepository<Cartao, Integer> {
    boolean existsByNumero(String numero);
    
    @Query("SELECT c.saldo FROM Cartao c WHERE c.numero = :numeroCartao")
    Optional<BigDecimal> getSaldoByNumero(String numeroCartao);

    @Query(value = "SELECT * FROM cartoes WHERE numero = :numeroCartao FOR UPDATE", nativeQuery = true)
    Optional<Cartao> findByNumeroWithLock(String numeroCartao);
    
    Optional<Cartao> findByNumero(String numeroCartao);
}
