package com.manager.customer.clienteejb.exemplo;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Exemplos práticos de como funciona JTA com diferentes tipos de transação
 * 
 * Esta classe demonstra os conceitos explicados na documentação JTA_EXPLAINED.md
 */
@Stateless
public class JTAExemploPratico {
    
    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;
    
    // ============================================
    // EXEMPLO 1: REQUIRED (Mais comum)
    // ============================================
    
    /**
     * REQUIRED: Usa transação existente ou cria nova
     * 
     * Este método será executado dentro de uma transação JTA.
     * O container gerencia tudo automaticamente:
     * - Se método chamar outro EJB com REQUIRED: reutiliza transação
     * - Se chamado isoladamente: cria nova transação
     * - Se exceção ocorrer: faz ROLLBACK automático
     * - Se sucesso: faz COMMIT automático
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void exemploRequired() {
        // Todas as operações abaixo estão na mesma transação
        // entityManager.persist(...);
        // entityManager.merge(...);
        // entityManager.remove(...);
        
        // Se qualquer operação falhar ou lançar exceção,
        // TODAS as operações anteriores fazem ROLLBACK automaticamente
        
        // Se tudo der certo, faz COMMIT automático no final do método
    }
    
    // ============================================
    // EXEMPLO 2: REQUIRED com Rollback
    // ============================================
    
    /**
     * Demonstra rollback automático em caso de exceção
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void exemploComRollbackAutomatico() {
        // Operação 1: Salva cliente
        // Cliente cliente = new Cliente(...);
        // entityManager.persist(cliente);
        
        // Operação 2: Validação que pode falhar
        // if (cliente.getCpf() == null) {
        //     throw new IllegalArgumentException("CPF inválido");
        //     // ↑ Ao lançar exceção, container faz ROLLBACK automático
        //     // Nada do que foi feito acima será salvo no banco
        // }
        
        // Se chegou aqui, tudo deu certo
        // Container fará COMMIT automático ao final do método
    }
    
    // ============================================
    // EXEMPLO 3: SUPPORTS (Para Consultas)
    // ============================================
    
    /**
     * SUPPORTS: Usa transação se existir, senão executa sem transação
     * 
     * Ideal para métodos de consulta (read-only).
     * Não precisa de transação, mas pode aproveitar se já existir.
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public void exemploSupports() {
        // Se já existe transação: usa ela (útil para consistência de leitura)
        // Se não existe: executa sem transação (mais eficiente)
        
        // Cliente cliente = entityManager.find(Cliente.class, id);
        // return cliente;
    }
    
    // ============================================
    // EXEMPLO 4: REQUIRES_NEW (Transação Isolada)
    // ============================================
    
    /**
     * REQUIRES_NEW: Sempre cria nova transação
     * 
     * Útil para operações que devem ser commitadas independentemente,
     * mesmo se a transação principal falhar.
     * 
     * Exemplo: Logs de auditoria que devem ser salvos mesmo se
     * a operação principal falhar.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void exemploRequiresNew() {
        // SEMPRE cria nova transação (mesmo se já existe uma)
        // Suspende transação atual se existir
        
        // LogAuditoria log = new LogAuditoria("Operação executada");
        // entityManager.persist(log);
        // Esta transação será commitada independentemente da transação principal
        
        // Útil para: logs, auditoria, notificações
    }
    
    // ============================================
    // EXEMPLO 5: MANDATORY (Exige Transação)
    // ============================================
    
    /**
     * MANDATORY: Exige que transação já exista
     * 
     * Lança exceção se não houver transação.
     * Útil para garantir que método só seja chamado dentro
     * de um contexto transacional maior.
     */
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    public void exemploMandatory() {
        // DEVE existir transação, senão lança:
        // EJBTransactionRequiredException
        
        // Útil quando você quer garantir que este método
        // sempre execute como parte de uma transação maior
    }
    
    // ============================================
    // EXEMPLO 6: Propagação de Transação
    // ============================================
    
    /**
     * Demonstra como transações se propagam entre EJBs
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void exemploPropagacaoTransacao() {
        // Transação inicia aqui
        
        // Chamada 1: Outro EJB com REQUIRED
        // clienteEjb.criarCliente(cliente);
        // ↑ Reutiliza a mesma transação
        
        // Chamada 2: Outro EJB com REQUIRED
        // enderecoEjb.adicionarEndereco(cliente, endereco);
        // ↑ Reutiliza a mesma transação
        
        // Chamada 3: Outro EJB com REQUIRED
        // telefoneEjb.adicionarTelefone(cliente, telefone);
        // ↑ Reutiliza a mesma transação
        
        // Todas as 3 operações estão na MESMA transação
        // Se QUALQUER uma falhar, TODAS fazem rollback
        // Se TODAS sucederem, faz commit de tudo junto
    }
    
    // ============================================
    // O QUE NÃO FAZER COM JTA
    // ============================================
    
    /**
     * ❌ ERRO: Não tente gerenciar transação manualmente com JTA
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void exemploErrado() {
        // ❌ ERRADO - Não funciona com JTA:
        // EntityTransaction tx = entityManager.getTransaction();
        // tx.begin();  // ERRO! EntityManager.getTransaction() retorna null com JTA
        // entityManager.persist(...);
        // tx.commit();  // ERRO!
        
        // ✅ CORRETO - Deixar container gerenciar:
        // entityManager.persist(...);  // Container faz commit/rollback automaticamente
    }
    
    // ============================================
    // EXEMPLO 7: Transação Distribuída (Futuro)
    // ============================================
    
    /**
     * JTA suporta transações distribuídas (múltiplos recursos)
     * 
     * Exemplo: Salvar no banco E enviar mensagem JMS
     * Se qualquer um falhar, ambos fazem rollback
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void exemploTransacaoDistribuida() {
        // Operação 1: Banco de dados
        // entityManager.persist(cliente);
        
        // Operação 2: Fila JMS (também participa da transação JTA)
        // jmsContext.send(destination, mensagem);
        
        // Se banco falhar: JMS não envia (rollback)
        // Se JMS falhar: banco não salva (rollback)
        // Se ambos sucederem: commit de ambos
    }
}

