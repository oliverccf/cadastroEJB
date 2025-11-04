# Configuração JTA no WildFly - Guia Completo

## 🎯 Visão Geral

Este guia mostra como configurar JTA no WildFly para sua aplicação ClienteEJB. O JTA permite que o WildFly gerencie transações automaticamente.

## 📋 Pré-requisitos

- WildFly instalado e rodando
- MySQL instalado e rodando
- Driver MySQL disponível no WildFly

## 🔧 Passo 1: Instalar Driver MySQL no WildFly

### Opção A: Via CLI (Recomendado)

```bash
# Conecte ao CLI do WildFly
./wildfly/bin/jboss-cli.sh --connect

# Instale o driver MySQL
module add --name=com.mysql --resources=/caminho/para/mysql-connector-j-9.1.0.jar --dependencies=jakarta.api,jakarta.transaction.api

# Registre o driver
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)

# Saia do CLI
quit
```

### Opção B: Via Arquivo

1. Crie a estrutura de módulo:
```bash
mkdir -p $WILDFLY_HOME/modules/com/mysql/main
```

2. Copie o driver:
```bash
cp mysql-connector-j-9.1.0.jar $WILDFLY_HOME/modules/com/mysql/main/
```

3. Crie `module.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="mysql-connector-j-9.1.0.jar"/>
    </resources>
    <dependencies>
        <module name="jakarta.api"/>
        <module name="jakarta.transaction.api"/>
    </dependencies>
</module>
```

## 📊 Passo 2: Configurar DataSource JTA

### Opção A: Via Admin Console (Interface Web)

1. Acesse: `http://localhost:9990/console`
2. Login: usuário e senha configurados
3. Navegue: Configuration → Subsystems → Datasources & Drivers → Datasources
4. Clique: **Add** → **Datasource**
5. Preencha:
   - **Name**: `mysqlDS`
   - **JNDI Name**: `java:jboss/datasources/mysqlDS`
   - **Driver**: `mysql`
   - Clique **Next**
6. Configuração de conexão:
   - **Connection URL**: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
   - **Username**: `root`
   - **Password**: `sua_senha`
   - Clique **Next**
7. Teste a conexão:
   - Clique **Test Connection**
   - Se sucesso, clique **Finish**

### Opção B: Via CLI (Linha de Comando)

```bash
./wildfly/bin/jboss-cli.sh --connect

# Criar DataSource JTA
/subsystem=datasources/data-source=mysqlDS:add( \
    jndi-name=java:jboss/datasources/mysqlDS, \
    driver-name=mysql, \
    connection-url=jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC, \
    user-name=root, \
    password=sua_senha, \
    jta=true, \
    enabled=true)

# Testar conexão
/subsystem=datasources/data-source=mysqlDS:test-connection-in-pool

# Recarregar configuração
reload

quit
```

### Opção C: Via Arquivo standalone.xml

Edite `$WILDFLY_HOME/standalone/configuration/standalone.xml`:

```xml
<subsystem xmlns="urn:jboss:domain:datasources:6.0">
    <datasources>
        <!-- DataSource JTA para MySQL -->
        <datasource jndi-name="java:jboss/datasources/mysqlDS" 
                    pool-name="mysqlDS" 
                    enabled="true" 
                    use-java-context="true">
            <connection-url>jdbc:mysql://localhost:3306/clientedb?useSSL=false&amp;serverTimezone=UTC</connection-url>
            <driver>mysql</driver>
            <pool>
                <min-pool-size>5</min-pool-size>
                <max-pool-size>20</max-pool-size>
                <prefill>true</prefill>
            </pool>
            <security>
                <user-name>root</user-name>
                <password>sua_senha</password>
            </security>
            <validation>
                <valid-connection-checker class-name="org.jboss.jca.adapters.jdbc.extensions.mysql.MySQLValidConnectionChecker"/>
                <background-validation>true</background-validation>
                <background-validation-millis>60000</background-validation-millis>
            </validation>
            <timeout>
                <idle-timeout-minutes>5</idle-timeout-minutes>
            </timeout>
        </datasource>
        
        <drivers>
            <driver name="mysql" module="com.mysql">
                <driver-class>com.mysql.cj.jdbc.Driver</driver-class>
            </driver>
        </drivers>
    </datasources>
</subsystem>
```

**⚠️ Importante**: Reinicie o WildFly após editar `standalone.xml` manualmente.

## 🔗 Passo 3: Configurar JNDI no Projeto

### Opção A: Usar JNDI Global (Recomendado)

Atualize `persistence.xml`:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd"
             version="3.2">
    <persistence-unit name="default" transaction-type="JTA">
        <!-- Usar JNDI global do WildFly -->
        <jta-data-source>java:jboss/datasources/mysqlDS</jta-data-source>
        
        <class>com.manager.customer.clienteejb.entity.Cliente</class>
        <class>com.manager.customer.clienteejb.entity.Endereco</class>
        <class>com.manager.customer.clienteejb.entity.Telefone</class>
        
        <properties>
            <property name="jakarta.persistence.schema-generation.database.action" value="update"/>
            <property name="hibernate.dialect" value="org.hibernate.dialect.MySQLDialect"/>
            <property name="hibernate.show_sql" value="true"/>
            <property name="hibernate.format_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

### Opção B: Configurar JNDI Local no web.xml

Se preferir usar `java:comp/env/jdbc/mysqlDS`, crie `src/main/webapp/WEB-INF/web.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee 
         https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
         version="6.0">
    
    <resource-ref>
        <res-ref-name>jdbc/mysqlDS</res-ref-name>
        <res-type>javax.sql.DataSource</res-type>
        <res-auth>Container</res-auth>
        <lookup-name>java:jboss/datasources/mysqlDS</lookup-name>
    </resource-ref>
    
</web-app>
```

## ⚙️ Passo 4: Configurar Transaction Manager (Opcional)

O WildFly já vem com Transaction Manager configurado. Se precisar personalizar:

### Via CLI

```bash
./wildfly/bin/jboss-cli.sh --connect

# Ver configuração atual
/subsystem=transactions:read-resource

# Configurar timeout padrão (em segundos)
/subsystem=transactions:write-attribute(name=default-timeout,value=300)

# Habilitar statistics
/subsystem=transactions:write-attribute(name=statistics-enabled,value=true)

# Recarregar
reload

quit
```

### Via standalone.xml

```xml
<subsystem xmlns="urn:jboss:domain:transactions:6.0">
    <core-environment>
        <process-id>
            <uuid/>
        </process-id>
    </core-environment>
    <recovery-environment socket-binding="txn-recovery-environment" 
                          status-socket-binding="txn-status-manager"/>
    <coordinator-environment 
        statistics-enabled="true"
        default-timeout="300"/>
</subsystem>
```

## ✅ Passo 5: Verificar Configuração

### Verificar DataSource

```bash
./wildfly/bin/jboss-cli.sh --connect

# Listar datasources
/subsystem=datasources:read-resource(recursive=true)

# Testar conexão
/subsystem=datasources/data-source=mysqlDS:test-connection-in-pool

# Ver status
/subsystem=datasources/data-source=mysqlDS:read-resource
```

### Verificar JTA

```bash
# Ver Transaction Manager
/subsystem=transactions:read-resource(recursive=true)

# Ver estatísticas (se habilitado)
/subsystem=transactions:read-attribute(name=statistics)
```

### Via Admin Console

1. Acesse: `http://localhost:9990/console`
2. **Datasources**: Configuration → Datasources → Ver `mysqlDS`
3. **Transactions**: Configuration → Transactions → Ver configurações
4. **Runtime**: Runtime → Datasources → Ver conexões ativas

## 🧪 Passo 6: Testar Aplicação

### 1. Deploy da Aplicação

```bash
# Copiar WAR para deployments
cp target/ClienteEJB-1.0-SNAPSHOT.war $WILDFLY_HOME/standalone/deployments/

# Ou via CLI
./wildfly/bin/jboss-cli.sh --connect
deploy /caminho/para/ClienteEJB-1.0-SNAPSHOT.war
```

### 2. Testar Endpoint REST

```bash
# Criar cliente
curl -X POST http://localhost:8080/ClienteEJB/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "cpf": "123.456.789-00",
    "email": "joao@email.com"
  }'

# Listar clientes
curl http://localhost:8080/ClienteEJB/api/clientes
```

### 3. Verificar Logs

```bash
tail -f $WILDFLY_HOME/standalone/log/server.log
```

Procure por:
- `WFLYJCA0001: Bound data source`
- `WFLYEJB0042: Started`
- Queries SQL (se `hibernate.show_sql=true`)

## 🔍 Troubleshooting

### Erro: "No datasource is bound to jndi name"

**Solução**: Verifique se o DataSource foi criado:
```bash
/subsystem=datasources/data-source=mysqlDS:read-resource
```

### Erro: "Could not find datasource"

**Solução**: Verifique o JNDI name em `persistence.xml`:
- Deve corresponder ao JNDI configurado no WildFly
- Formato: `java:jboss/datasources/mysqlDS` ou `java:comp/env/jdbc/mysqlDS`

### Erro: "Cannot acquire connection"

**Solução**: 
1. Verifique se MySQL está rodando
2. Teste conexão: `/subsystem=datasources/data-source=mysqlDS:test-connection-in-pool`
3. Verifique credenciais (usuário/senha)
4. Verifique se o banco `clientedb` existe

### Erro: "Transaction timeout"

**Solução**: Aumente timeout:
```bash
/subsystem=transactions:write-attribute(name=default-timeout,value=600)
reload
```

### Ver Logs de Transação

Adicione ao `standalone.xml`:
```xml
<subsystem xmlns="urn:jboss:domain:logging:8.0">
    <logger category="org.jboss.jca">
        <level name="DEBUG"/>
    </logger>
    <logger category="com.arjuna">
        <level name="DEBUG"/>
    </logger>
</subsystem>
```

## 📝 Checklist Final

- [ ] Driver MySQL instalado no WildFly
- [ ] DataSource JTA criado e testado
- [ ] `persistence.xml` configurado com `transaction-type="JTA"`
- [ ] JNDI name correto em `persistence.xml`
- [ ] Banco de dados `clientedb` criado
- [ ] Aplicação deployada
- [ ] Teste de conexão bem-sucedido
- [ ] Endpoint REST funcionando

## 🎓 Resumo

**Configuração JTA no WildFly:**

1. ✅ Instalar driver MySQL como módulo
2. ✅ Criar DataSource JTA (via Console, CLI ou XML)
3. ✅ Configurar `persistence.xml` com JNDI correto
4. ✅ Deploy e testar

**O WildFly gerencia transações automaticamente!** Não precisa configurar nada além do DataSource. O container cuida do resto! 🚀

