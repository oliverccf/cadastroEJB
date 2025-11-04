# Pool de EJBs - Como Funciona na Arquitetura

## 🎯 Visão Geral

O **ClienteEjbImpl** já está configurado para usar pooling de EJBs! A anotação `@Stateless` faz com que o container (WildFly, Payara, GlassFish, etc.) gerencie automaticamente um pool de instâncias.

## 🔄 Como Funciona o Pooling Automático

### 1. **EJB Stateless (Atual - ClienteEjbImpl)**

```java
@Stateless  // ← Esta anotação habilita o pooling automático
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ClienteEjbImpl implements ClienteEjb {
    // ...
}
```

**Características:**
- ✅ Pool gerenciado pelo container
- ✅ Instâncias são reutilizáveis e stateless (sem estado)
- ✅ Múltiplas requisições simultâneas são atendidas por instâncias diferentes do pool
- ✅ Instâncias são criadas/destruídas conforme demanda
- ✅ Thread-safe por natureza

**Fluxo de Requisições:**
```
Requisição 1 → Container → Pega instância do pool → Processa → Retorna ao pool
Requisição 2 → Container → Pega instância do pool → Processa → Retorna ao pool
Requisição 3 → Container → Pega instância do pool → Processa → Retorna ao pool
```

## 📊 Configuração do Pool

### WildFly / JBoss EAP

Crie o arquivo: `src/main/webapp/WEB-INF/jboss-ejb3.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jboss:ejb-jar xmlns:jboss="http://www.jboss.com/xml/ns/javaee"
               xmlns="http://java.sun.com/xml/ns/javaee"
               xmlns:s="urn:security"
               version="3.1"
               impl-version="2.0">
    
    <assembly-descriptor>
        <s:security>
            <ejb-name>*</ejb-name>
            <s:security-domain>other</s:security-domain>
        </s:security>
    </assembly-descriptor>
    
    <!-- Configuração do Pool para ClienteEjbImpl -->
    <pool-config>
        <bean-instance-pool-ref bean-instance-pool-ref-name="slsb-strict-max-pool"/>
    </pool-config>
    
    <!-- Pool customizado -->
    <pools>
        <bean-instance-pool>
            <pool-name>ClienteEjbPool</pool-name>
            <max-pool-size>20</max-pool-size>
            <timeout>60000</timeout>
            <timeout-unit>MILLISECONDS</timeout-unit>
        </bean-instance-pool>
    </pools>
    
</jboss:ejb-jar>
```

### Standalone.xml (WildFly)

Para configurar pools globais no WildFly, edite o arquivo `standalone.xml`:

```xml
<subsystem xmlns="urn:jboss:domain:ejb3:14.0">
    <!-- Pool padrão para Stateless EJBs -->
    <strict-max-bean-instance-pools>
        <slsb-strict-max-pool 
            name="slsb-strict-max-pool" 
            max-pool-size="20"
            instance-acquisition-timeout="5"
            instance-acquisition-timeout-unit="MINUTES"/>
    </strict-max-bean-instance-pools>
    
    <!-- Configurações de cache -->
    <cache name="simple"/>
    <passivation-stores>
        <passivation-store name="infinispan" 
                           cache-container="ejb" 
                           max-size="10000"/>
    </passivation-stores>
</subsystem>
```

### Payara / GlassFish

Crie o arquivo: `src/main/webapp/WEB-INF/glassfish-ejb-jar.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE glassfish-ejb-jar PUBLIC 
    "-//GlassFish.org//DTD GlassFish Application Server 3.1 EJB 3.1//EN" 
    "http://glassfish.org/dtds/glassfish-ejb-jar_3_1-1.dtd">
<glassfish-ejb-jar>
    <enterprise-beans>
        <ejb>
            <ejb-name>ClienteEjbImpl</ejb-name>
            <bean-pool>
                <steady-pool-size>8</steady-pool-size>
                <resize-quantity>2</resize-quantity>
                <max-pool-size>32</max-pool-size>
                <pool-idle-timeout-in-seconds>300</pool-idle-timeout-in-seconds>
            </bean-pool>
        </ejb>
    </enterprise-beans>
</glassfish-ejb-jar>
```

## 🎯 Tipos de EJBs e Pooling

### @Stateless (Atual - ClienteEjbImpl)
- **Pool Size**: Configurável (padrão: 20-50 instâncias)
- **Uso**: Para serviços sem estado como nosso EJB
- **Vantagem**: Escalabilidade horizontal

### @Singleton
- **Pool Size**: Apenas 1 instância (singleton)
- **Uso**: Para serviços compartilhados, cache, configuração
- **Exemplo**: Se precisássemos de um cache compartilhado

### @Stateful
- **Pool Size**: Uma instância por cliente (session)
- **Uso**: Para manter estado entre chamadas
- **Não recomendado** para APIs REST stateless

## 📈 Monitoramento do Pool

### Via JMX (Java Management Extensions)

Você pode monitorar o pool de EJBs através de MBeans:

```java
// Exemplo de monitoramento (pode ser adicionado ao ClienteResource ou um endpoint de admin)
@GET
@Path("/pool-stats")
public Response getPoolStats() {
    // Acessar MBean do pool via JMX
    // Retornar estatísticas de uso
}
```

### WildFly Management Console

Acesse: `http://localhost:9990/console`
- Navegue até: Runtime → EJBs → Pools

## 🚀 Otimizações Recomendadas

### 1. Tamanho do Pool

**Fórmula aproximada:**
```
Pool Size = (Número de Threads Simultâneas) × 1.5
```

**Configuração recomendada para produção:**
- `min-pool-size`: 5-10 instâncias
- `max-pool-size`: 20-50 instâncias (ou baseado em carga)

### 2. Timeout de Aquisição

Configure um timeout razoável para evitar deadlocks:
- `timeout`: 30-60 segundos
- Se não houver instâncias disponíveis, a requisição aguarda ou falha

### 3. Connection Pool vs EJB Pool

⚠️ **Importante**: O pool de EJBs é diferente do pool de conexões JPA!

- **EJB Pool**: Gerencia instâncias do EJB (`@Stateless`)
- **Connection Pool**: Gerencia conexões com o banco de dados (`EntityManager`)

Ambos devem ser configurados adequadamente.

## 🔧 Exemplo: Adicionar Anotação de Pool Customizada

Se quiser usar anotações específicas (depende do servidor):

```java
@Stateless
@Pool(value = ClienteEjbPool.class)  // Pool customizado (WildFly)
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ClienteEjbImpl implements ClienteEjb {
    // ...
}
```

## 📝 Arquitetura Atual

```
┌─────────────────────────────────────────────┐
│         REST API (ClienteResource)          │
│         @Path("/clientes")                  │
└──────────────────┬──────────────────────────┘
                   │ @EJB injection
                   ▼
┌─────────────────────────────────────────────┐
│      EJB Pool (Gerenciado pelo Container)  │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │Instância │ │Instância │ │Instância │   │
│  │   1      │ │   2      │ │   ...    │   │
│  └──────────┘ └──────────┘ └──────────┘   │
└──────────────────┬──────────────────────────┘
                   │ @PersistenceContext
                   ▼
┌─────────────────────────────────────────────┐
│   Connection Pool (EntityManager / JPA)     │
│     ┌────┐ ┌────┐ ┌────┐ ┌────┐           │
│     │Conn│ │Conn│ │Conn│ │Conn│           │
│     └────┘ └────┘ └────┘ └────┘           │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│           MySQL Database                    │
└─────────────────────────────────────────────┘
```

## ✅ Benefícios do Pooling Atual

1. **Performance**: Instâncias reutilizáveis, menos overhead de criação
2. **Escalabilidade**: Suporta múltiplas requisições simultâneas
3. **Recursos**: Controle eficiente de memória e threads
4. **Transações**: Cada instância gerencia suas próprias transações JTA

## 🎓 Conclusão

Seu `ClienteEjbImpl` **já está usando pooling automaticamente**! O container gerencia o pool de forma transparente. Você só precisa configurar o tamanho do pool baseado na carga esperada da aplicação.

