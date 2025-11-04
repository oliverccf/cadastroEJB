# Como Funciona o Pool de EJBs - Explicação Simplificada

## 🎯 Resposta Rápida

**O pool de EJBs já está funcionando na sua arquitetura!** A anotação `@Stateless` no `ClienteEjbImpl` faz com que o container (WildFly, Payara, etc.) gerencie automaticamente um pool de instâncias.

## 📊 Fluxo Visual

```
┌─────────────────────────────────────────────────────────────┐
│                    REST API Request                         │
│              POST /api/clientes                             │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              ClienteResource                                │
│         @EJB ClienteEjb clienteEjb                          │
│                                                              │
│  clienteEjb.criarCliente(...)  ◄── Injeção do proxy EJB    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│         Container EJB (WildFly/Payara/GlassFish)            │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │           EJB Pool Manager                         │    │
│  │                                                     │    │
│  │  1. Recebe chamada do proxy                        │    │
│  │  2. Busca instância disponível no pool             │    │
│  │  3. Se não houver, cria nova (até max-pool-size)   │    │
│  │  4. Se pool cheio, aguarda (timeout)               │    │
│  │  5. Executa método na instância                    │    │
│  │  6. Retorna instância ao pool após execução        │    │
│  └────────────────────────────────────────────────────┘    │
│                                                              │
│  ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐           │
│  │Inst. │ │Inst. │ │Inst. │ │Inst. │ │Inst. │  ...      │
│  │  1   │ │  2   │ │  3   │ │  4   │ │  5   │           │
│  │      │ │      │ │      │ │      │ │      │           │
│  │[Livre]│ │[Uso] │ │[Livre]│ │[Livre]│ │[Uso] │           │
│  └──────┘ └──────┘ └──────┘ └──────┘ └──────┘           │
│    ▲        │        ▲        ▲        │                 │
│    │        │        │        │        │                 │
│    └────────┴────────┴────────┴────────┘                 │
│              Pool de Instâncias Stateless                 │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│            ClienteEjbImpl (Instância do Pool)               │
│                                                              │
│  @PersistenceContext EntityManager entityManager            │
│  └─► Usa Connection Pool do JPA                             │
│                                                              │
│  criarCliente(Cliente cliente) {                            │
│      // Lógica de negócio                                   │
│      // Transação JTA gerenciada automaticamente            │
│      entityManager.persist(cliente);                        │
│      return cliente;                                         │
│  }                                                           │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│         EntityManager (Connection Pool)                     │
│                                                              │
│  ┌────┐ ┌────┐ ┌────┐ ┌────┐                              │
│  │Conn│ │Conn│ │Conn│ │Conn│                              │
│  └────┘ └────┘ └────┘ └────┘                              │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                  MySQL Database                             │
└─────────────────────────────────────────────────────────────┘
```

## 🔄 Ciclo de Vida de uma Instância no Pool

1. **Requisição chega**: `POST /api/clientes`
2. **Container busca instância**: Verifica se há instância livre no pool
3. **Se disponível**: Pega instância do pool e executa método
4. **Se não disponível e pool não cheio**: Cria nova instância
5. **Se pool cheio**: Aguarda até uma instância ficar livre (ou timeout)
6. **Execução**: Instância executa `criarCliente()`
7. **Finalização**: Instância retorna ao pool (fica disponível para próxima requisição)
8. **Reutilização**: Mesma instância pode ser usada por outra requisição

## ⚙️ Configuração Atual vs Personalizada

### 🔵 Configuração Automática (Atual)
- Container usa configuração padrão
- Geralmente: 20-50 instâncias no pool
- Funciona "out of the box"

### 🟢 Configuração Personalizada
- Arquivo: `src/main/webapp/WEB-INF/jboss-ejb3.xml`
- Permite configurar:
  - `max-pool-size`: Máximo de instâncias
  - `timeout`: Tempo de espera
  - Pool customizado por EJB

## 🎭 Cenários de Uso

### Cenário 1: Carga Baixa (1-5 requisições simultâneas)
```
Pool: [Inst1] [Inst2] [Inst3] ... [Inst20]
Uso:  [✓]     [✓]     [✗]     ... [✗]
Resultado: Apenas 2-3 instâncias são usadas
```

### Cenário 2: Carga Média (10-15 requisições simultâneas)
```
Pool: [Inst1] [Inst2] ... [Inst15] [Inst16] ... [Inst30]
Uso:  [✓]     [✓]     ... [✓]     [✗]      ... [✗]
Resultado: ~15 instâncias ativas
```

### Cenário 3: Carga Alta (50+ requisições simultâneas)
```
Pool: [Inst1] [Inst2] ... [Inst30] [Aguardando...]
Uso:  [✓]     [✓]     ... [✓]     [Timeout]
Resultado: Pool cheio, novas requisições aguardam ou falham
```

## 🔍 Monitoramento

### Via REST API
```bash
# Ver informações do pool
GET http://localhost:8080/ClienteEJB/api/pool-monitor

# Ver informações detalhadas
GET http://localhost:8080/ClienteEJB/api/pool-monitor/info
```

### Via Console do Servidor
- **WildFly**: http://localhost:9990/console → Runtime → EJBs → Pools
- **Payara**: http://localhost:4848 → Monitoring → EJB Monitoring

## ✅ Vantagens do Pooling

1. **Performance**: Instâncias reutilizáveis = menos overhead
2. **Memória**: Controle eficiente de uso de memória
3. **Threads**: Instâncias são thread-safe
4. **Escalabilidade**: Suporta múltiplas requisições simultâneas
5. **Automático**: Gerenciado pelo container, sem código extra

## 🚨 Importante

- ✅ **Já está funcionando** - Não precisa fazer nada!
- ⚠️ Pool de EJBs ≠ Pool de Conexões (são diferentes)
- 📊 Configure o tamanho do pool baseado na carga esperada
- 🔍 Monitore o uso em produção para ajustar se necessário

## 🎓 Resumo

Seu `ClienteEjbImpl` com `@Stateless` já usa pooling automaticamente. O container gerencia tudo de forma transparente. Você só precisa configurar o tamanho do pool se quiser otimizar para sua carga específica.

