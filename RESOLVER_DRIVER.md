# Resolver Erro "Invalid driver name" no WildFly

## 🔴 Problema

O erro "Invalid driver name" ocorre porque o driver MySQL ainda não foi instalado no WildFly. Você precisa instalar o driver **antes** de criar o DataSource.

## ✅ Solução: Instalar Driver MySQL Primeiro

### Opção 1: Via CLI (Recomendado - Mais Rápido)

1. **Conecte ao CLI do WildFly:**
```bash
./wildfly/bin/jboss-cli.sh --connect
```

2. **Encontre o caminho do driver MySQL:**
   - Se você baixou o driver, encontre onde está o arquivo `mysql-connector-j-9.1.0.jar`
   - Ou baixe de: https://dev.mysql.com/downloads/connector/j/

3. **Instale o módulo MySQL:**
```bash
module add --name=com.mysql \
  --resources=/CAMINHO/COMPLETO/para/mysql-connector-j-9.1.0.jar \
  --dependencies=jakarta.api,jakarta.transaction.api
```

   **Exemplo (ajuste o caminho):**
```bash
module add --name=com.mysql \
  --resources=/Users/oliver/Downloads/mysql-connector-j-9.1.0.jar \
  --dependencies=jakarta.api,jakarta.transaction.api
```

4. **Registre o driver JDBC:**
```bash
/subsystem=datasources/jdbc-driver=mysql:add( \
    driver-name=mysql, \
    driver-module-name=com.mysql, \
    driver-class-name=com.mysql.cj.jdbc.Driver)
```

5. **Verifique se foi instalado:**
```bash
/subsystem=datasources/jdbc-driver=mysql:read-resource
```

6. **Sair:**
```bash
quit
```

### Opção 2: Via Interface Web (Admin Console)

1. **Primeiro, instale o driver via CLI** (siga Opção 1 acima)
2. Depois volte ao Admin Console e o driver "mysql" estará disponível

## 🎯 Depois de Instalar o Driver

Agora você pode:

1. **Voltar ao Admin Console** (não precisa recarregar, o driver já estará disponível)
2. **Criar o DataSource:**
   - No campo "Driver Name", selecione "mysql" do dropdown
   - Ou digite "mysql" (agora não dará erro)
3. **Preencha os outros campos:**
   - Connection URL: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
   - Username: `root`
   - Password: sua senha do MySQL

## 🚀 Script Automatizado

Se quiser automatizar tudo, execute:

```bash
# 1. Ajuste o caminho do driver no script
# 2. Execute:
./wildfly-setup.sh
```

Ou execute diretamente os comandos CLI acima.

## ✅ Verificação

Depois de instalar, verifique se o driver está disponível:

```bash
./wildfly/bin/jboss-cli.sh --connect
/subsystem=datasources:read-children-names(child-type=jdbc-driver)
```

Deve mostrar: `["mysql"]`

## 📝 Resumo

**Ordem correta:**
1. ✅ Instalar driver MySQL (módulo)
2. ✅ Registrar driver JDBC
3. ✅ Criar DataSource no Admin Console

**Erro atual:** Você pulou os passos 1 e 2! Faça eles primeiro via CLI.

