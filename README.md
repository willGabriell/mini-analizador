# Mini Autorizador

Sistema de autorização de transações para cartões de Vale Refeição e Vale Alimentação.

## Sobre o Projeto

O Mini Autorizador é uma aplicação Spring Boot que simula o funcionamento de um autorizador de transações, responsável por validar e processar pagamentos realizados com cartões de benefícios. O sistema implementa regras de autorização, controle de saldo e tratamento de concorrência.

**Principais Funcionalidades:**
- Criação de cartões com saldo inicial de R$ 500,00
- Consulta de saldo
- Autorização de transações com validações de segurança
- Controle de concorrência para transações simultâneas
- Criptografia de senhas com BCrypt

---

## Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 4.0.1**
  - Spring Web
  - Spring Data JPA
  - Spring Security
  - Spring Validation
- **MySQL 5.7**
- **Hibernate**
- **Lombok**
- **Maven**
- **JUnit 5 + Mockito**
- **Swagger/OpenAPI 3**
---

## Arquitetura e Decisões Técnicas

### 1. Arquitetura em Camadas

O projeto segue uma arquitetura em camadas bem definida, respeitando o princípio de **Separação de Responsabilidades**:

```
┌─────────────────┐
│   Controller    │  → Recebe requisições HTTP, valida entrada, retorna respostas
└────────┬────────┘
         │
┌────────▼────────┐
│     Service     │  → Contém lógica de negócio e orquestração
└────────┬────────┘
         │
┌────────▼────────┐
│   Repository    │  → Responsável pela persistência no banco de dados
└────────┬────────┘
         │
┌────────▼────────┐
│    Database     │  → MySQL
└─────────────────┘
```

**Camadas:**
- **Controller**: Responsável apenas por HTTP (status codes, headers, validação de entrada)
- **Service**: Contém toda a lógica de negócio
- **Repository**: Acesso a dados e queries
- **DTOs**: Transferência de dados entre camadas

---

### 2. Strategy Pattern para Validações

Para implementar as **3 regras de autorização** de forma extensível, foi adotado o **Strategy Pattern**:

```java
public interface ValidadorTransacao {
    void validar(Cartao cartao, TransacaoRequestDTO request);
}
```

**Validadores Implementados:**

1. **ValidadorSenha**: Verifica se a senha informada corresponde à senha criptografada do cartão
2. **ValidadorSaldo**: Verifica se o cartão possui saldo suficiente para a transação

**Fluxo de Validação:**
```
TransacaoService
    ↓
1. Busca cartão (valida existência via Optional.orElseThrow)
    ↓
2. ValidadorSenha (valida senha)
    ↓
3. ValidadorSaldo (valida saldo)
    ↓
4. Debita saldo e persiste
```

**Vantagens do Strategy Pattern:**
- **Single Responsibility**: Cada validador tem uma única responsabilidade
- **Open/Closed**: Fácil adicionar novas regras sem modificar código existente
- **Testabilidade**: Cada validador pode ser testado isoladamente
- **Sem IFs**: Código limpo e funcional
- **Extensibilidade**: Novos validadores são injetados automaticamente pelo Spring

---

### 3. Controle de Concorrência - Pessimistic Locking

Para garantir consistência em cenários de **múltiplas transações simultâneas** no mesmo cartão, foi implementado **Pessimistic Locking** usando JPA:

```java
@Query(value = "SELECT * FROM cartoes WHERE numero = :numero FOR UPDATE", nativeQuery = true)
Optional<Cartao> findByNumeroWithLock(@Param("numero") String numeroCartao);
```

**Problema que resolve:**
```
Cenário: Cartão com R$ 10,00 de saldo
Thread 1: Tenta debitar R$ 10,00
Thread 2: Tenta debitar R$ 10,00 (simultâneo)

Sem lock: Ambas leem saldo R$ 10,00 → Ambas debitam → Saldo final = -R$ 10,00

Com lock: Thread 1 trava o registro → Debita R$ 10,00 (saldo = R$ 0,00)
          Thread 2 espera o lock → Tenta debitar → Saldo insuficiente
```

**Por que Pessimistic Locking?**
- Garante consistência absoluta (impossível saldo negativo)
- Simples de implementar (uma query nativa)
- Funciona em múltiplas instâncias da aplicação (lock é no banco)
- Adequado para alta contenção (muitas transações no mesmo cartão)
- Sem necessidade de retry logic (diferente de Optimistic Locking)

**Alternativas consideradas:**
- Optimistic Locking (@Version): Requer retry logic, maior complexidade
- Redis Distributed Lock: Dependência externa adicional (overkill para o escopo)
- Isolation Level SERIALIZABLE: Impacto severo na performance

---

### 4. Segurança

#### Autenticação HTTP Basic
- Configurada via Spring Security
- Credenciais fixas: `username` / `password`
- Todas as requisições exigem autenticação

#### Criptografia de Senhas
- Senhas dos cartões **nunca armazenadas em texto plano**
- Algoritmo: **BCrypt** (hash one-way com salt)
- Validação usando `passwordEncoder.matches()`

#### Validação de Entrada
- Bean Validation (`@Valid`, `@Pattern`, `@NotBlank`)
- Validação de formato: número do cartão (16 dígitos), senha (4 dígitos)
- Tratamento global de exceções via `@RestControllerAdvice`

---

## Estrutura do Projeto

```
src/main/java/com/autorizador/
├── controller/
│   ├── CartaoController.java           # Endpoints de cartão
│   ├── TransacaoController.java        # Endpoints de transação
│   └── GlobalExceptionHandler.java     # Tratamento global de exceções
├── service/
│   ├── CartaoService.java              # Lógica de negócio - Cartão
│   └── TransacaoService.java           # Lógica de negócio - Transação
├── validation/
│   ├── ValidadorTransacao.java         # Interface do Strategy Pattern
│   ├── ValidadorSenha.java             # Validador de senha
│   └── ValidadorSaldo.java             # Validador de saldo
├── repository/
│   └── CartaoRepository.java           # Persistência e queries
├── model/
│   └── Cartao.java                     # Entidade JPA
├── dto/
│   ├── cartao/
│   │   ├── CartaoRequestDTO.java       # Request - Criar cartão
│   │   └── CartaoResponseDTO.java      # Response - Cartão criado
│   └── transacao/
│       └── TransacaoRequestDTO.java    # Request - Realizar transação
├── enums/
│   └── ErroTransacao.java              # Enum com motivos de rejeição
├── exception/
│   ├── ObjectAlreadyExistsException.java
│   └── TransacaoNaoAutorizadaException.java
└── config/
    ├── SecurityConfig.java             # Configuração Spring Security
    └── OpenApiConfig.java              # Configuração Swagger

src/test/java/com/autorizador/
├── controller/
│   ├── CartaoControllerTest.java       # Testes unitários - CartaoController
│   └── TransacaoControllerTest.java    # Testes unitários - TransacaoController
│
├── service/
│   ├── CartaoServiceTest.java          # Testes unitários - CartaoService
│   ├── TransacaoServiceTest.java       # Testes unitários - TransacaoService
│   └── validation/
│
├── validation/
│   ├── ValidadorSenhaTest.java     # Testes unitários - ValidadorSenha
│   └── ValidadorSaldoTest.java     # Testes unitários - ValidadorSaldo
│
└── integration/
    ├── TransacaoIntegrationTest.java   # Testes de integração
    └── ConcorrenciaIntegrationTest.java # Testes de concorrência
```

---

## Como Executar

### Pré-requisitos

- **Java 21** ou superior
- **Maven 3.8+**
- **MySQL:** usar o docker-compose fornecido

### 1. Clonar o repositório

```bash
git clone https://github.com/willGabriell/mini-analizador.git
cd mini-autorizador
```

### 2. Subir o banco de dados (Docker)

```bash
docker-compose up -d
```

O docker-compose irá subir:
- MySQL na porta `3306`
- Database: `miniautorizador`
- User: `root` / Password: 

### 3. Executar a aplicação

```bash
mvn spring-boot:run
```

A aplicação estará disponível em: **`http://localhost:8080`**

### 4. Acessar a documentação Swagger

Abra no navegador:
```
http://localhost:8080/swagger-ui.html
```

---

## API - Contratos dos Serviços

Todos os endpoints exigem **autenticação HTTP Basic**:
- **Username:** `username`
- **Password:** `password`

### 1. Criar Novo Cartão

```http
POST /cartoes
Content-Type: application/json
Authorization: Basic dXNlcm5hbWU6cGFzc3dvcmQ=

{
    "numeroCartao": "6549873025634501",
    "senha": "1234"
}
```

**Respostas:**

**201 Created** - Cartão criado com sucesso
```json
{
    "numeroCartao": "6549873025634501",
    "senha": "1234"
}
```

**422 Unprocessable Entity** - Cartão já existe
```json
{
    "numeroCartao": "6549873025634501",
    "senha": "1234"
}
```

**400 Bad Request** - Dados inválidos (validação)
```json
{
    "numeroCartao": "O número do cartão deve conter exatamente 16 dígitos numéricos",
    "senha": "A senha deve conter exatamente 4 dígitos numéricos"
}
```

**401 Unauthorized** - Falha na autenticação

---

### 2. Consultar Saldo do Cartão

```http
GET /cartoes/{numeroCartao}
Authorization: Basic dXNlcm5hbWU6cGFzc3dvcmQ=
```

**Exemplo:**
```http
GET /cartoes/6549873025634501
```

**Respostas:**

**200 OK** - Saldo retornado
```
495.50
```

**404 Not Found** - Cartão não encontrado (sem body)

**401 Unauthorized** - Falha na autenticação

---

### 3. Realizar Transação

```http
POST /transacoes
Content-Type: application/json
Authorization: Basic dXNlcm5hbWU6cGFzc3dvcmQ=

{
    "numeroCartao": "6549873025634501",
    "senhaCartao": "1234",
    "valor": 10.00
}
```

**Respostas:**

**200 OK** - Transação autorizada (sem body)

**422 Unprocessable Entity** - Transação não autorizada

Motivos possíveis (retornados no body):
```
SALDO_INSUFICIENTE
```
```
SENHA_INVALIDA
```
```
CARTAO_INEXISTENTE
```

**400 Bad Request** - Dados inválidos (validação)

**401 Unauthorized** - Falha na autenticação

---

## Testes

### Cobertura de Testes

O projeto possui uma suíte completa de testes cobrindo todos os cenários especificados no desafio:

#### **Testes Unitários** (com Mockito)

**CartaoServiceTest:**
- Criação de cartão com sucesso
- Tentativa de criar cartão duplicado (422)
- Consulta de saldo de cartão existente
- Consulta de saldo de cartão inexistente (404)

**TransacaoServiceTest:**
- Transação autorizada com sucesso (debita saldo corretamente)
- Transação rejeitada - cartão inexistente
- Transação rejeitada - senha inválida
- Transação rejeitada - saldo insuficiente
- Validadores são chamados na ordem correta
- Nenhuma alteração persiste em caso de falha

**ValidadorSenhaTest:**
- Senha correta não lança exceção
- Senha incorreta lança `SENHA_INVALIDA`

**ValidadorSaldoTest:**
- Saldo suficiente não lança exceção
- Saldo exato (igual ao valor) não lança exceção
- Saldo insuficiente lança `SALDO_INSUFICIENTE`

---

#### **Testes de Integração** (com banco real)

**TransacaoIntegrationTest:**
- Criação de cartão e verificação de saldo inicial (R$ 500,00)
- Realização de múltiplas transações até esgotar saldo
- 51ª transação rejeitada por saldo insuficiente
- Transação rejeitada com senha inválida
- Transação rejeitada com cartão inexistente
- Saldo não é alterado em caso de rejeição

**ConcorrenciaIntegrationTest:**
- 2 threads tentando debitar R$ 10,00 de cartão com R$ 10,00
- Apenas 1 transação é autorizada
- Saldo final é R$ 0,00 (nunca negativo)
- Pessimistic Lock funciona corretamente

---

### Executar Testes

```bash
# Todos os testes
mvn test

# Apenas testes unitários
mvn test -Dtest="*Test"

# Apenas testes de integração
mvn test -Dtest="*IntegrationTest"
```

---

## Regras de Negócio Implementadas

Uma transação é **autorizada** se **TODAS** as seguintes condições forem atendidas:

1. **O cartão existe** no sistema
2. **A senha do cartão está correta**
3. **O cartão possui saldo disponível** (saldo >= valor da transação)

Caso **qualquer uma** dessas regras não seja atendida, a transação é **rejeitada** com o motivo específico:

| Regra Violada | Código de Erro Retornado |
|---------------|--------------------------|
| Cartão não existe | `CARTAO_INEXISTENTE` |
| Senha incorreta | `SENHA_INVALIDA` |
| Saldo insuficiente | `SALDO_INSUFICIENTE` |

---

## Desafios Implementados

### Desafio 1: Código sem `if`

O código foi desenvolvido **minimizando ao máximo o uso de `if` statements**. De toda a aplicação, apenas **2 `if`** foram mantidos em situações específicas onde alternativas funcionais comprometariam significativamente a legibilidade do código.

**Técnicas utilizadas para evitar `if`:**
- `Optional.filter().orElseThrow()` para validações booleanas
- Strategy Pattern para polimorfismo e decisões baseadas em tipos
- Lambdas e method references para transformações
- Streams e programação funcional para iterações
- `forEach` ao invés de loops tradicionais

**Benefícios:**
- Código mais declarativo e expressivo
- Menos acoplamento
- Melhor testabilidade
- Favorece imutabilidade

---

### Desafio 2: Controle de Concorrência

Implementado **Pessimistic Locking** para garantir que transações simultâneas no mesmo cartão sejam processadas de forma sequencial, evitando:

- Race conditions
- Saldo negativo
- Lost updates

**Teste de Concorrência:**
```
Cartão com R$ 10,00
Thread 1: POST /transacoes (valor: R$ 10,00) → 200 OK (saldo final: R$ 0,00)
Thread 2: POST /transacoes (valor: R$ 10,00) → 422 (SALDO_INSUFICIENTE)
```

---

## Boas Práticas Aplicadas

### SOLID

- **S**ingle Responsibility: Cada classe tem uma responsabilidade única
- **O**pen/Closed: Extensível via Strategy Pattern sem modificar código
- **L**iskov Substitution: Validadores são intercambiáveis
- **I**nterface Segregation: Interfaces coesas e específicas
- **D**ependency Inversion: Depende de abstrações (ValidadorTransacao)

### Clean Code

- Nomes descritivos e autoexplicativos
- Métodos pequenos e focados
- DTOs para separar camadas
- Logging apropriado (INFO, WARN, ERROR, DEBUG)
- Constantes nomeadas (evita magic numbers)
- Uso de records para DTOs (imutabilidade)

### REST

- Códigos HTTP semânticos (201, 200, 404, 422, 401)
- Endpoints RESTful
- Versionamento implícito via URL
- Documentação OpenAPI/Swagger

### Testes

- Padrão AAA (Arrange, Act, Assert)
- Testes unitários isolados com mocks
- Testes de integração com banco real
- Nomes descritivos: `metodo_cenario_resultado`
- Testes significativos (não apenas cobertura de linhas)

---

## Configuração de Segurança

### Spring Security

```java
@Bean
public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
    UserDetails user = User.builder()
        .username("username")
        .password(passwordEncoder.encode("password"))
        .roles("USER")
        .build();
    
    return new InMemoryUserDetailsManager(user);
}

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

### Criptografia de Senhas dos Cartões

- Mesmo `PasswordEncoder` usado para cartões
- Hash BCrypt com salt automático
- Validação: `passwordEncoder.matches(senhaPlana, hashArmazenado)`