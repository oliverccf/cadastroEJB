# Corrigir Erro de Conexão no DataSource WildFly

## ✅ Verificações - MySQL está OK!

- ✅ MySQL está rodando
- ✅ Porta 3306 está acessível
- ✅ Banco `clientedb` existe
- ✅ Usuário `root` funciona

## 🔧 Problema: Configuração do DataSource

O erro "Test Connection Failed" geralmente é causado por:

### 1. Verificar URL de Conexão

No Admin Console, verifique se a URL está **exatamente** assim:

```
jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC
```

**⚠️ Importante:**
- Use `localhost` (não `127.0.0.1` ou IP do Docker)
- Porta deve ser `3306`
- Banco deve ser `clientedb`
- Parâmetros `useSSL=false&serverTimezone=UTC` são importantes

### 2. Verificar Credenciais

- **Username**: `root`
- **Password**: `root`

### 3. Verificar Driver

- **Driver Name**: `mysql`
- O driver deve estar instalado (você já fez isso)

### 4. Testar Conexão Manualmente

No Admin Console, clique em **"Details"** ao lado do erro para ver a mensagem exata.

## 🚀 Solução Passo a Passo

### Passo 1: Verificar Configurações Atuais

No Admin Console:
1. Vá em: **Configuration** → **Subsystems** → **Datasources & Drivers** → **Datasources**
2. Clique em **MySqlDS** (ou o nome que você deu)
3. Verifique todas as configurações

### Passo 2: Editar DataSource

Se necessário, edite o DataSource:

1. Clique em **Edit**
2. Verifique:
   - **Connection URL**: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
   - **Username**: `root`
   - **Password**: `root`
3. Clique em **Save**

### Passo 3: Testar Conexão

1. Clique em **Test Connection**
2. Se falhar, clique em **Details** para ver o erro específico

### Passo 4: Possíveis Erros e Soluções

#### Erro: "Access denied for user"
**Solução**: Verifique usuário e senha. Use `root` / `root`

#### Erro: "Unknown database"
**Solução**: 
```bash
docker exec -it mysql-cliente mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS clientedb;"
```

#### Erro: "Connection refused"
**Solução**: 
- Verifique se MySQL está rodando: `docker ps | grep mysql`
- Aguarde 30 segundos após iniciar MySQL

#### Erro: "Communications link failure"
**Solução**: 
- Verifique se porta 3306 está acessível
- Tente usar `127.0.0.1` em vez de `localhost` na URL

## 📝 Configuração Correta (Copy-Paste)

**Connection URL:**
```
jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC
```

**Username:**
```
root
```

**Password:**
```
root
```

**Driver:**
```
mysql
```

## ✅ Teste Final

Após configurar, teste a conexão. Se ainda falhar:

1. Clique em **Details** para ver o erro completo
2. Verifique logs do WildFly: `$WILDFLY_HOME/standalone/log/server.log`
3. Procure por erros relacionados a MySQL

## 🔍 Verificar Logs do WildFly

```bash
tail -f /Users/oliver/development/wildfly-38.0.0.Final/standalone/log/server.log | grep -i mysql
```

