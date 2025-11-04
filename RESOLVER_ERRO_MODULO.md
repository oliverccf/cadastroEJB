# Resolver Erro: Module for driver [com.mysql] or one of it dependencies is missing

## 🔴 Problema

O erro ocorre porque o WildFly não encontra os módulos de dependência. Isso pode acontecer por:
1. Nomes de módulos diferentes na versão do WildFly
2. Dependências não necessárias
3. Módulo não instalado corretamente

## ✅ Solução 1: Instalar Sem Dependências (Mais Simples)

O WildFly pode gerenciar as dependências automaticamente. Tente:

```bash
$WILDFLY_HOME/bin/jboss-cli.sh --connect

# Instalar sem especificar dependências
module add --name=com.mysql --resources=/CAMINHO/COMPLETO/bin/mysql-connector-j-9.5.0.jar

# Registrar driver
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)

quit
```

## ✅ Solução 2: Criar Módulo Manualmente (Mais Confiável)

### Passo 1: Criar estrutura de diretórios

```bash
mkdir -p $WILDFLY_HOME/modules/com/mysql/main
```

### Passo 2: Copiar driver

```bash
cp /Users/oliver/develop/mcom-test/ClienteEJB/bin/mysql-connector-j-9.5.0.jar \
   $WILDFLY_HOME/modules/com/mysql/main/
```

### Passo 3: Criar module.xml

Crie o arquivo `$WILDFLY_HOME/modules/com/mysql/main/module.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="mysql-connector-j-9.5.0.jar"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
```

### Passo 4: Registrar driver via CLI

```bash
$WILDFLY_HOME/bin/jboss-cli.sh --connect

/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload

quit
```

## ✅ Solução 3: Verificar Módulos Disponíveis

Para descobrir quais módulos estão disponíveis no seu WildFly:

```bash
$WILDFLY_HOME/bin/jboss-cli.sh --connect

# Listar módulos
module list

# Ver conteúdo de um módulo específico
module read-resource --name=javax.api
module read-resource --name=jakarta.api

quit
```

## 🚀 Script Automatizado (Recomendado)

Execute o script corrigido que criei:

```bash
./instalar-driver-corrigido.sh
```

Ele tenta primeiro sem dependências, e se falhar, cria o módulo manualmente.

## 📝 Comandos Completos (Copy-Paste)

Ajuste o caminho do driver e execute:

```bash
# 1. Criar estrutura
mkdir -p $WILDFLY_HOME/modules/com/mysql/main

# 2. Copiar driver (AJUSTE O CAMINHO)
cp /Users/oliver/develop/mcom-test/ClienteEJB/bin/mysql-connector-j-9.5.0.jar \
   $WILDFLY_HOME/modules/com/mysql/main/

# 3. Criar module.xml
cat > $WILDFLY_HOME/modules/com/mysql/main/module.xml <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="mysql-connector-j-9.5.0.jar"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

# 4. Registrar via CLI
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS
```

## ✅ Verificar Instalação

```bash
$WILDFLY_HOME/bin/jboss-cli.sh --connect
/subsystem=datasources/jdbc-driver=mysql:read-resource
quit
```

## 🎯 Por que funciona agora?

A solução manual cria o `module.xml` com dependências que existem no WildFly:
- `java.sql` - API SQL padrão
- `javax.api` - APIs Jakarta/Javax
- `javax.transaction.api` - API de transações

Esses módulos existem em todas as versões do WildFly.

