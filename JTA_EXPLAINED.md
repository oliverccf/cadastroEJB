# JTA (Java Transaction API) - Explicação Completa

## 🎯 O que é JTA?

**JTA (Java Transaction API)** é uma especificação da Java/Jakarta EE que permite gerenciar transações distribuídas de forma declarativa e automática. O **container EJB gerencia as transações** para você.

## 🔍 JTA vs Resource-Local (Transação Local)

### JTA (Atual no Projeto) ✅

```xml
<!-- persistence.xml -->
<persistence-unit name="default" transaction-type="JTA">
    <jta-data-source>java:comp/env/jdbc/mysqlDS</jta-data-source>
</persistence-unit>
```

**Características:**
- ✅ Transações gerenciadas pelo **container** (WildFly, Payara, etc.)
- ✅ Suporta **transações distribuídas** (múltiplos recursos)
- ✅ **Declarativo** - você não gerencia manualmente
- ✅ **Propagação automática** entre EJBs
- ✅ **Rollback automático** em caso de exceção
- ✅ Funciona com **@TransactionAttribute**

### Resource-Local ❌ (Não usado aqui)

```xml
<persistence-unit name="default" transaction-type="RESOURCE_LOCAL">
    <!-- Sem jta-data-source -->
</persistence-unit>
```

**Características:**
- ❌ Transações **gerenciadas manualmente** pelo código
- ❌ Apenas **um recurso** (ex: apenas banco de dados)
- ❌ Precisa chamar `begin()`, `commit()`, `rollback()` manualmente
- ❌ Não funciona bem com EJBs
- ✅ Usado em aplicações standalone (sem container)

## 🏗️ Arquitetura JTA no Projeto Atual

```
┌─────────────────────────────────────────────────────────┐
│              ClienteResource (REST)                      │
│                                                          │
│  @POST /api/clientes                                    │
│  criarCliente(ClienteDTO dto) {                         │
│      clienteEjb.criarCliente(cliente);  ◄─── Chama EJB │
│  }                                                       │
└───────────────────┬─────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────────┐
│        Container EJB (WildFly/Payara)                   │
│                                                          │
│  ┌─────────────────────────────────────────────────┐   │
│  │      Transaction Manager (JTA)                  │   │
│  │                                                  │   │
│  │  1. Intercepta chamada do método                │   │
│  │  2. Verifica @TransactionAttribute              │   │
│  │  3. Cria/Nova/Junta transação conforme tipo    │   │
│  │  4. Injeta EntityManager vinculado à transação │   │
│  │  5. Executa método do EJB                      │   │
│  │  6. Se sucesso: COMMIT automático              │   │
│  │  7. Se exceção: ROLLBACK automático            │   │
│  └─────────────────────────────────────────────────┘   │
└───────────────────┬─────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────────┐
│           ClienteEjbImpl                                │
│                                                          │
│  @Stateless                                              │
│  @TransactionAttribute(REQUIRED)  ◄─── Tipo de transação│
│                                                          │
│  @PersistenceContext                                    │
│  EntityManager entityManager  ◄─── Vinculado à transação│
│                                                          │
│  criarCliente(Cliente cliente) {                        │
│      entityManager.persist(cliente);                    │
│      // Não precisa fazer commit/rollback manualmente!  │
│      // Container faz isso automaticamente              │
│  }                                                       │
└───────────────────┬─────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────────┐
│         EntityManager (JPA)                             │
│                                                          │
│  EntityManager está vinculado à transação JTA atual     │
│  Todas as operações (persist, merge, remove)            │
│  são executadas dentro da mesma transação               │
└───────────────────┬─────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────────┐
│              MySQL Database                             │
│                                                          │
│  BEGIN TRANSACTION  ◄─── Automático (JTA)              │
│    INSERT INTO clientes ...                             │
│    INSERT INTO enderecos ...                            │
│    INSERT INTO telefones ...                            │
│  COMMIT  ◄─── Automático se sucesso                    │
│  ou ROLLBACK  ◄─── Automático se exceção               │
└─────────────────────────────────────────────────────────┘
```

## 🎯 Tipos de @TransactionAttribute

### 1. REQUIRED (Padrão e Mais Usado) ✅

```java
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public Cliente criarCliente(Cliente cliente) {
    entityManager.persist(cliente);
    // Se já existe transação: usa ela
    // Se não existe: cria nova transação
}
```

**Comportamento:**
- Se **já existe** transação: **reutiliza** ela
- Se **não existe**: **cria nova** transação
- Ideal para a maioria dos casos

**Exemplo:**
```java
// Cenário 1: Chamada direta (sem transação existente)
clienteEjb.criarCliente(cliente);
// → Cria nova transação, executa, faz commit

// Cenário 2: Chamada dentro de outro método com transação
@TransactionAttribute(REQUIRED)
public void processarPedido(Pedido pedido) {
    clienteEjb.criarCliente(pedido.getCliente());  // Reutiliza transação
    // Ambas operações na mesma transação
}
```

### 2. REQUIRES_NEW

```java
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public void logAuditoria(String acao) {
    entityManager.persist(new Log(acao));
    // SEMPRE cria nova transação (mesmo se já existe uma)
}
```

**Comportamento:**
- **SEMPRE cria** nova transação
- Suspende transação atual se existir
- Útil para logs, auditoria (não deve fazer rollback junto)

### 3. SUPPORTS

```java
@TransactionAttribute(TransactionAttributeType.SUPPORTS)
public Cliente buscarClientePorId(Long id) {
    // Se existe transação: usa ela
    // Se não existe: executa sem transação (read-only)
}
```

**Comportamento:**
- Usa transação **se existir**
- Executa **sem transação** se não existir
- Ideal para **consultas** (leituras)

### 4. MANDATORY

```java
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public void atualizarSaldo(Conta conta) {
    // DEVE existir transação, senão lança exceção
}
```

**Comportamento:**
- **Exige** que transação já exista
- Lança exceção se não existir
- Útil para operações que **precisam** estar em transação maior

### 5. NOT_SUPPORTED

```java
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public void processarArquivo(String arquivo) {
    // Suspende transação atual (se existir)
    // Executa sem transação
}
```

**Comportamento:**
- **Suspende** transação atual se existir
- Executa **sem transação**
- Raro de usar

### 6. NEVER

```java
@TransactionAttribute(TransactionAttributeType.NEVER)
public void validarDados(String dados) {
    // NUNCA pode haver transação
    // Lança exceção se transação existir
}
```

**Comportamento:**
- **Nunca** pode haver transação
- Lança exceção se transação existir
- Muito raro

## 💡 Exemplos Práticos no Projeto

### Exemplo 1: Criação com Rollback Automático

```java
@TransactionAttribute(REQUIRED)
public Cliente criarCliente(Cliente cliente) {
    entityManager.persist(cliente);  // 1. Insere cliente
    
    // Simula erro
    if (cliente.getCpf() == null) {
        throw new IllegalArgumentException("CPF inválido");
    }
    
    // Se chegar aqui, faz COMMIT automático
    // Se lançar exceção, faz ROLLBACK automático
}
```

**Fluxo:**
1. Container inicia transação JTA
2. `persist()` adiciona à transação (ainda não commitou)
3. Exceção lançada
4. Container faz **ROLLBACK automático** (nada é salvo no banco)

### Exemplo 2: Múltiplas Operações na Mesma Transação

```java
@TransactionAttribute(REQUIRED)
public Cliente criarClienteCompleto(Cliente cliente) {
    // Todas essas operações estão na MESMA transação
    entityManager.persist(cliente);           // Cliente
    
    for (Endereco endereco : cliente.getEnderecos()) {
        entityManager.persist(endereco);      // Endereços
    }
    
    for (Telefone telefone : cliente.getTelefones()) {
        entityManager.persist(telefone);      // Telefones
    }
    
    // Se QUALQUER uma falhar, TODAS fazem rollback (tudo ou nada)
    // Se TODAS sucederem, faz commit de tudo junto
}
```

### Exemplo 3: Propagação de Transação

```java
@TransactionAttribute(REQUIRED)
public void processarVenda(Venda venda) {
    // Transação inicia aqui
    
    clienteEjb.atualizarCliente(venda.getCliente());  // REUTILIZA transação
    estoqueEjb.baixarEstoque(venda.getItens());       // REUTILIZA transação
    financeiroEjb.registrarPagamento(venda);          // REUTILIZA transação
    
    // Se qualquer uma falhar, TODAS fazem rollback
    // Se todas sucederem, faz commit de tudo junto
}
```

## 🔄 Ciclo de Vida de uma Transação JTA

```
1. Método EJB é chamado
   ↓
2. Container verifica @TransactionAttribute
   ↓
3. Container cria/obtém transação JTA
   ↓
4. Container injeta EntityManager vinculado à transação
   ↓
5. Método executa (persist, merge, remove, etc.)
   │
   ├─► Sucesso? → COMMIT automático
   │
   └─► Exceção? → ROLLBACK automático
```

## ✅ Vantagens do JTA

1. **Simplicidade**: Você não gerencia commit/rollback manualmente
2. **Consistência**: Garante ACID (Atomicidade, Consistência, Isolamento, Durabilidade)
3. **Propagação**: Transações se propagam automaticamente entre EJBs
4. **Distribuído**: Pode coordenar múltiplos recursos (banco, JMS, etc.)
5. **Declarativo**: Configuração via anotações (@TransactionAttribute)

## ⚠️ Importante no Projeto

### ✅ Configuração Atual (Correta)

```xml
<!-- persistence.xml -->
<persistence-unit transaction-type="JTA">  <!-- ✅ JTA -->
    <jta-data-source>java:comp/env/jdbc/mysqlDS</jta-data-source>
</persistence-unit>
```

```java
// ClienteEjbImpl.java
@Stateless
@TransactionAttribute(REQUIRED)  // ✅ Tipo de transação
public class ClienteEjbImpl {
    @PersistenceContext  // ✅ Vincula EntityManager à transação JTA
    private EntityManager entityManager;
}
```

### ❌ O que NÃO fazer com JTA

```java
// ❌ ERRO: Não pode gerenciar transação manualmente
EntityTransaction tx = entityManager.getTransaction();
tx.begin();  // ERRO! Não funciona com JTA
entityManager.persist(cliente);
tx.commit();  // ERRO!
```

```java
// ✅ CORRETO: Deixar container gerenciar
entityManager.persist(cliente);  // Container faz commit/rollback
```

## 🎓 Resumo

**JTA no seu projeto:**
- ✅ Configurado em `persistence.xml` (`transaction-type="JTA"`)
- ✅ Container gerencia transações automaticamente
- ✅ `@TransactionAttribute(REQUIRED)` define comportamento
- ✅ Não precisa fazer commit/rollback manualmente
- ✅ Rollback automático em caso de exceção
- ✅ Transações se propagam entre EJBs

**Resultado:** Código mais simples, seguro e confiável! 🚀

