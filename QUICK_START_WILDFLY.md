# Quick Start - Configurar JTA no WildFly

## 🚀 Passos Rápidos

### 1. Instalar Driver MySQL

```bash
# Via CLI
./wildfly/bin/jboss-cli.sh --connect

module add --name=com.mysql \
  --resources=/caminho/mysql-connector-j-9.1.0.jar \
  --dependencies=jakarta.api,jakarta.transaction.api

/subsystem=datasources/jdbc-driver=mysql:add( \
    driver-name=mysql, \
    driver-module-name=com.mysql, \
    driver-class-name=com.mysql.cj.jdbc.Driver)
```

### 2. Criar DataSource JTA

```bash
/subsystem=datasources/data-source=mysqlDS:add( \
    jndi-name=java:jboss/datasources/mysqlDS, \
    driver-name=mysql, \
    connection-url=jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC, \
    user-name=root, \
    password=sua_senha, \
    jta=true, \
    enabled=true)
```

### 3. Testar

```bash
/subsystem=datasources/data-source=mysqlDS:test-connection-in-pool
```

### 4. Criar Banco de Dados

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS clientedb;"
```

### 5. Deploy

```bash
cp target/ClienteEJB-1.0-SNAPSHOT.war $WILDFLY_HOME/standalone/deployments/
```

## ✅ Checklist

- [ ] Driver MySQL instalado
- [ ] DataSource criado e testado
- [ ] Banco `clientedb` criado
- [ ] `persistence.xml` com JNDI correto
- [ ] Aplicação deployada

## 📝 persistence.xml

```xml
<persistence-unit transaction-type="JTA">
    <jta-data-source>java:jboss/datasources/mysqlDS</jta-data-source>
</persistence-unit>
```

## 🎯 Pronto!

O JTA já está configurado! O WildFly gerencia transações automaticamente.

