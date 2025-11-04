#!/bin/bash

# Script para testar conexão MySQL do WildFly

echo "🔍 Testando Configuração MySQL para WildFly"
echo "============================================="
echo ""

# 1. Verificar MySQL
echo "1️⃣  Verificando MySQL..."
if docker ps | grep -q mysql-cliente; then
    echo "   ✅ MySQL está rodando"
else
    echo "   ❌ MySQL não está rodando"
    echo "   Execute: docker start mysql-cliente"
    exit 1
fi

# 2. Testar conexão
echo ""
echo "2️⃣  Testando conexão..."
RESULT=$(docker exec mysql-cliente mysql -u root -proot -e "SELECT 'OK' as Status;" 2>&1 | grep -v "Warning" | grep -c "OK")
if [ $RESULT -gt 0 ]; then
    echo "   ✅ Conexão MySQL funcionando"
else
    echo "   ❌ Erro na conexão MySQL"
    exit 1
fi

# 3. Verificar banco
echo ""
echo "3️⃣  Verificando banco clientedb..."
RESULT=$(docker exec mysql-cliente mysql -u root -proot -e "SHOW DATABASES;" 2>&1 | grep -c "clientedb")
if [ $RESULT -gt 0 ]; then
    echo "   ✅ Banco clientedb existe"
else
    echo "   ⚠️  Banco clientedb não existe"
    echo "   Criando banco..."
    docker exec mysql-cliente mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS clientedb;"
    echo "   ✅ Banco criado"
fi

# 4. Verificar porta
echo ""
echo "4️⃣  Verificando porta 3306..."
if nc -zv localhost 3306 2>&1 | grep -q "succeeded"; then
    echo "   ✅ Porta 3306 está acessível"
else
    echo "   ❌ Porta 3306 não está acessível"
    exit 1
fi

# 5. Mostrar configurações corretas
echo ""
echo "✅ TUDO ESTÁ CORRETO!"
echo ""
echo "📋 Use estas configurações no WildFly Admin Console:"
echo ""
echo "   Connection URL:"
echo "   jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC"
echo ""
echo "   Username: root"
echo "   Password: root"
echo "   Driver: mysql"
echo ""
echo "🧪 Teste a conexão no Admin Console!"
echo ""

