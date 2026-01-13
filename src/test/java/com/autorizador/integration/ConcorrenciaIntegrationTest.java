package com.autorizador.integration;

import com.autorizador.dto.transacao.TransacaoRequestDTO;
import com.autorizador.model.Cartao;
import com.autorizador.repository.CartaoRepository;
import com.autorizador.service.TransacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ConcorrenciaIntegrationTest {

    @Autowired
    private TransacaoService transacaoService;
    
    @Autowired
    private CartaoRepository cartaoRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private TransactionTemplate transactionTemplate;
    
    private static final String NUMERO_CARTAO = "1234567890123456";
    private static final String SENHA = "1234";
    
    @BeforeEach
    void setUp() {
        cartaoRepository.deleteAll();
        
        transactionTemplate.execute(status -> {
            Cartao cartao = Cartao.builder()
                    .numero(NUMERO_CARTAO)
                    .senha(passwordEncoder.encode(SENHA))
                    .saldo(new BigDecimal("10.00"))
                    .build();
            
            cartaoRepository.save(cartao);
            return null;
        });
    }

    @Test
    void deveTratarConcorrenciaCorretamente() throws InterruptedException {
        int numThreads = 2;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numThreads);
        
        AtomicInteger sucessos = new AtomicInteger(0);
        AtomicInteger falhas = new AtomicInteger(0);
        
        TransacaoRequestDTO dto = new TransacaoRequestDTO(NUMERO_CARTAO, SENHA, new BigDecimal("10.00"));
        
        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    
                    transactionTemplate.execute(status -> {
                        try {
                            transacaoService.realizarTransacao(dto);
                            sucessos.incrementAndGet();
                        } catch (Exception e) {
                            falhas.incrementAndGet();
                            System.out.println("Thread falhou: " + e.getMessage());
                        }
                        return null;
                    });
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }
        
        Thread.sleep(100);
        startLatch.countDown();
        
        boolean finished = endLatch.await(15, TimeUnit.SECONDS);
        assertTrue(finished, "Threads não terminaram no tempo esperado");
        
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        
        System.out.println("Sucessos: " + sucessos.get());
        System.out.println("Falhas: " + falhas.get());
        
        assertEquals(1, sucessos.get(), "Apenas 1 transação deve ter sucesso");
        assertEquals(1, falhas.get(), "1 transação deve falhar");
        
        BigDecimal saldoFinal = transactionTemplate.execute(status -> {
            Cartao cartao = cartaoRepository.findByNumero(NUMERO_CARTAO).orElseThrow();
            return cartao.getSaldo();
        });
        
        assertEquals(new BigDecimal("0.00"), saldoFinal, "Saldo deve ser zero (nunca negativo)");
    }
}
