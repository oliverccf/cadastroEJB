# Diagnosticar Problema de Conexão MySQL no WildFly

## 🔍 Checklist de Diagnóstico

### 1. Verificar se MySQL está rodando

```bash
docker ps | grep mysql
```

**Se não estiver rodando:**
```bash
docker start mysql-cliente
# ou
./mysql-start.sh
```

### 2. Verificar se MySQL está pronto

```bash
docker logs mysql-cliente --tail 20
```

Procure por: `ready for connections` ou `Server startup complete`

### 3. Testar conexão direta

```bash
docker exec -it mysql-cliente mysql -u root -proot -e "SHOW DATABASES;"
```

Deve mostrar `clientedb` na lista.

### 4. Verificar configurações do DataSource no WildFly

No Admin Console, verifique:

- **Connection URL**: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
- **Username**: `root`
- **Password**: `root`
- **Driver**: `mysql` (deve estar instalado)

### 5. Verificar se porta 3306 está acessível

```bash
nc -zv localhost 3306
# ou
telnet localhost 3306
```

### 6. Verificar se banco existe

```bash
docker exec -it mysql-cliente mysql -u root -proot -e "USE clientedb; SHOW TABLES;"
```

## 🔧 Soluções Comuns

### Problema: "Connection refused"

**Solução:**
- MySQL não está rodando: `docker start mysql-cliente`
- Aguarde 30-40 segundos após iniciar
- Verifique logs: `docker logs mysql-cliente`

### Problema: "Access denied"

**Solução:**
- Verifique usuário e senha no DataSource
- Use: `root` / `root`
- Teste: `docker exec -it mysql-cliente mysql -u root -proot`

### Problema: "Unknown database 'clientedb'"

**Solução:**
```bash
docker exec -it mysql-cliente mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS clientedb;"
```

### Problema: "Connection timeout"

**Solução:**
- Verifique se porta 3306 está livre: `lsof -i :3306`
- Verifique firewall
- Tente conectar de fora do Docker primeiro

## 📝 Configuração Correta do DataSource

No WildFly Admin Console:

1. **Connection URL**: 
   ```
   jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC
   ```

2. **Username**: `root`

3. **Password**: `root`

4. **Driver**: `mysql` (deve estar instalado)

5. **Test Connection**: Deve funcionar após configurar corretamente

## 🚀 Script de Teste Completo

```bash
#!/bin/bash
echo "1. Verificando MySQL..."
docker ps | grep mysql || echo "❌ MySQL não está rodando"

echo "2. Verificando logs..."
docker logs mysql-cliente --tail 5

echo "3. Testando conexão..."
docker exec mysql-cliente mysql -u root -proot -e "SHOW DATABASES;" || echo "❌ Erro de conexão"

echo "4. Verificando banco clientedb..."
docker exec mysql-cliente mysql -u root -proot -e "USE clientedb; SHOW TABLES;" || echo "❌ Banco não existe ou erro"
```

## ✅ Próximos Passos

1. Verifique se MySQL está rodando
2. Aguarde 30-40 segundos após iniciar
3. Teste conexão manual
4. Verifique configurações no Admin Console
5. Clique em "Details" no erro para ver mais informações

