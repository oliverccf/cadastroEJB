# JTA vs Resource-Local - Comparação Prática

## 📊 Comparação Rápida

| Aspecto | JTA (Atual) ✅ | Resource-Local ❌ |
|---------|---------------|-------------------|
| **Gerenciamento** | Container gerencia automaticamente | Você gerencia manualmente |
| **Commit/Rollback** | Automático | Manual (`tx.commit()`, `tx.rollback()`) |
| **Configuração** | `transaction-type="JTA"` | `transaction-type="RESOURCE_LOCAL"` |
| **DataSource** | `jta-data-source` | `non-jta-data-source` |
| **Uso com EJBs** | ✅ Recomendado | ❌ Não funciona bem |
| **Transações Distribuídas** | ✅ Suporta | ❌ Não suporta |
| **Propagação** | ✅ Automática | ❌ Manual |
| **Complexidade** | ✅ Simples (declarativo) | ❌ Complexo (imperativo) |

## 🔍 Exemplo Prático: Código Comparado

### ❌ Resource-Local (Manual - NÃO usar com EJBs)

```java
// persistence.xml
<persistence-unit transaction-type="RESOURCE_LOCAL">
    <!-- Sem jta-data-source -->
    <properties>
        <property name="jakarta.persistence.jdbc.url" value="..."/>
    </properties>
</persistence-unit>

// Código Java
public class ClienteDAO {
    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("default");
    
    public void criarCliente(Cliente cliente) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();  // ← Gerenciamento manual
        
        try {
            tx.begin();  // ← Você inicia
            em.persist(cliente);
            tx.commit();  // ← Você faz commit
        } catch (Exception e) {
            tx.rollback();  // ← Você faz rollback
            throw e;
        } finally {
            em.close();
        }
    }
}
```

**Problemas:**
- ❌ Muito código boilerplate (try/catch/finally)
- ❌ Fácil esquecer rollback em caso de erro
- ❌ Não funciona bem com EJBs
- ❌ Não suporta transações distribuídas

### ✅ JTA (Automático - USAR com EJBs)

```java
// persistence.xml
<persistence-unit transaction-type="JTA">
    <jta-data-source>java:comp/env/jdbc/mysqlDS</jta-data-source>
</persistence-unit>

// Código Java (Atual)
@Stateless
@TransactionAttribute(REQUIRED)  // ← Declarativo
public class ClienteEjbImpl {
    @PersistenceContext
    private EntityManager entityManager;
    
    public Cliente criarCliente(Cliente cliente) {
        // Apenas a lógica de negócio!
        entityManager.persist(cliente);
        // Container gerencia commit/rollback automaticamente
        return cliente;
    }
}
```

**Vantagens:**
- ✅ Código simples e limpo
- ✅ Commit/Rollback automático
- ✅ Funciona perfeitamente com EJBs
- ✅ Suporta transações distribuídas
- ✅ Propagação automática entre EJBs

## 🎯 Quando Usar Cada Um?

### ✅ Use JTA (Atual) quando:
- ✅ Desenvolvendo com EJBs
- ✅ Aplicação em container (WildFly, Payara, etc.)
- ✅ Precisa de transações distribuídas
- ✅ Quer código mais simples
- ✅ Quer propagação automática de transações

### ❌ Use Resource-Local quando:
- ✅ Aplicação standalone (sem container)
- ✅ Apenas um recurso (ex: apenas banco de dados)
- ✅ Não usa EJBs
- ✅ Precisa de controle total manual

## 📈 Fluxo Comparado

### Resource-Local (Manual)
```
Método chamado
    ↓
tx.begin()  ← Você faz
    ↓
entityManager.persist(...)
    ↓
try {
    tx.commit()  ← Você faz
} catch {
    tx.rollback()  ← Você faz
}
```

### JTA (Automático) ✅
```
Método chamado
    ↓
Container intercepta
    ↓
Cria/obtém transação JTA  ← Container faz
    ↓
entityManager.persist(...)
    ↓
Sucesso? → COMMIT automático  ← Container faz
Exceção? → ROLLBACK automático  ← Container faz
```

## 💡 Exemplo Real do Projeto

### Criação de Cliente Completo

**Com JTA (Atual):**
```java
@TransactionAttribute(REQUIRED)
public Cliente criarCliente(Cliente cliente) {
    // Salva cliente
    entityManager.persist(cliente);
    
    // Salva endereços (cascade automático)
    // Já está na mesma transação!
    
    // Salva telefones (cascade automático)
    // Já está na mesma transação!
    
    // Se qualquer um falhar, TODOS fazem rollback automaticamente
    // Se todos sucederem, faz commit de tudo junto
    return cliente;
}
```

**Se fosse Resource-Local:**
```java
public Cliente criarCliente(Cliente cliente) {
    EntityManager em = emf.createEntityManager();
    EntityTransaction tx = em.getTransaction();
    
    try {
        tx.begin();
        
        em.persist(cliente);
        for (Endereco e : cliente.getEnderecos()) {
            em.persist(e);
        }
        for (Telefone t : cliente.getTelefones()) {
            em.persist(t);
        }
        
        tx.commit();
        return cliente;
    } catch (Exception e) {
        tx.rollback();  // Fácil esquecer isso!
        throw e;
    } finally {
        em.close();
    }
}
```

## 🎓 Conclusão

**Seu projeto usa JTA** ✅ - A escolha correta para EJBs!

- Mais simples
- Mais seguro (rollback automático)
- Mais poderoso (transações distribuídas)
- Melhor integração com EJBs

**Continue usando JTA!** 🚀

