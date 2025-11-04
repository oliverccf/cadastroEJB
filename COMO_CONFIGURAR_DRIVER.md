# Como Configurar Driver MySQL no WildFly - Guia Rápido

## ✅ Driver Encontrado!

O driver MySQL está em: `./bin/mysql-connector-j-9.5.0.jar`

## 🚀 Opção 1: Usar Script Automatizado (Recomendado)

Execute o script que criei:

```bash
./configurar-driver.sh
```

O script vai:
1. ✅ Verificar se o driver existe
2. ✅ Perguntar o caminho do WildFly
3. ✅ Instalar o módulo MySQL
4. ✅ Registrar o driver JDBC
5. ✅ Verificar se funcionou

**Pronto!** O driver estará disponível no Admin Console.

## 🛠️ Opção 2: Comandos Manuais (CLI)

Se preferir fazer manualmente:

### 1. Abra o CLI do WildFly

```bash
# Ajuste o caminho do WildFly
$WILDFLY_HOME/bin/jboss-cli.sh --connect
# ou
/path/to/wildfly/bin/jboss-cli.sh --connect
```

### 2. Execute os comandos

```bash
# Instalar módulo (ajuste o caminho absoluto)
module add --name=com.mysql \
  --resources=/CAMINHO/COMPLETO/para/bin/mysql-connector-j-9.5.0.jar \
  --dependencies=jakarta.api,jakarta.transaction.api

# Registrar driver
/subsystem=datasources/jdbc-driver=mysql:add( \
    driver-name=mysql, \
    driver-module-name=com.mysql, \
    driver-class-name=com.mysql.cj.jdbc.Driver)

# Verificar
/subsystem=datasources/jdbc-driver=mysql:read-resource

# Sair
quit
```

### 3. Exemplo com caminho absoluto

Se você está em `/Users/oliver/develop/mcom-test/ClienteEJB`, use:

```bash
module add --name=com.mysql \
  --resources=/Users/oliver/develop/mcom-test/ClienteEJB/bin/mysql-connector-j-9.5.0.jar \
  --dependencies=jakarta.api,jakarta.transaction.api
```

## 🎯 Opção 3: Via Admin Console

1. Acesse: `http://localhost:9990/console`
2. Vá em: **Configuration** → **Subsystems** → **Datasources & Drivers** → **Drivers**
3. Clique em **Add** → **JDBC Driver**
4. Preencha:
   - **Driver Name**: `mysql`
   - **Driver Class Name**: `com.mysql.cj.jdbc.Driver`
   - **Driver JAR File**: Clique em Browse e selecione: `bin/mysql-connector-j-9.5.0.jar`
5. Clique em **Next** → **Finish**

## ✅ Verificar se Funcionou

Depois de instalar, verifique:

```bash
$WILDFLY_HOME/bin/jboss-cli.sh --connect
/subsystem=datasources:read-children-names(child-type=jdbc-driver)
quit
```

Deve mostrar: `["mysql"]`

## 📝 Próximos Passos

Depois que o driver estiver instalado:

1. **Criar DataSource** no Admin Console:
   - Configuration → Datasources & Drivers → Datasources
   - Add → Datasource
   - **Driver**: Agora você pode selecionar `mysql`! ✅

2. **Configurar DataSource**:
   - Name: `mysqlDS`
   - JNDI: `java:jboss/datasources/mysqlDS`
   - Connection URL: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
   - Username: `root`
   - Password: sua senha

## 🎉 Pronto!

Com o driver instalado, você pode criar o DataSource sem o erro "Invalid driver name"!

