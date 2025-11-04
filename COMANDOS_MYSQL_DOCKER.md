# Comandos MySQL Docker - Guia Rápido

## 🚀 Iniciar MySQL

### Opção 1: Script Automatizado
```bash
./iniciar-mysql.sh
```

### Opção 2: Comando Direto

**Criar e iniciar container:**
```bash
docker run -d \
  --name mysql-cliente \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=clientedb \
  -e MYSQL_USER=cliente \
  -e MYSQL_PASSWORD=cliente123 \
  -p 3306:3306 \
  mysql:9.5.0
```

**Ou se já existe:**
```bash
docker start mysql-cliente
```

## 📋 Informações de Conexão

- **Host**: localhost
- **Porta**: 3306
- **Banco**: clientedb
- **Usuário root**: root
- **Senha root**: root
- **Usuário**: cliente
- **Senha**: cliente123

## 🔍 Comandos Úteis

### Ver logs
```bash
docker logs mysql-cliente
docker logs -f mysql-cliente  # seguir logs
```

### Conectar ao MySQL
```bash
docker exec -it mysql-cliente mysql -u root -proot
```

### Conectar ao banco específico
```bash
docker exec -it mysql-cliente mysql -u root -proot clientedb
```

### Parar MySQL
```bash
docker stop mysql-cliente
```

### Iniciar MySQL
```bash
docker start mysql-cliente
```

### Remover container
```bash
docker stop mysql-cliente
docker rm mysql-cliente
```

### Ver status
```bash
docker ps | grep mysql
```

## ✅ Testar Conexão

Após iniciar, aguarde ~30 segundos e teste:

```bash
docker exec -it mysql-cliente mysql -u root -proot -e "SHOW DATABASES;"
```

Deve mostrar `clientedb` na lista!

## 🔧 Configurar no WildFly

Use essas configurações no DataSource:

- **Connection URL**: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
- **Username**: `root`
- **Password**: `root`

