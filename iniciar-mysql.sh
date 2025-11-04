#!/bin/bash

# Script simples para iniciar MySQL no Docker

echo "🐬 Iniciando MySQL no Docker"
echo "============================"
echo ""

# Verificar se já existe container
if docker ps -a | grep -q mysql-cliente; then
    echo "📦 Container MySQL já existe"
    echo "▶️  Iniciando container existente..."
    docker start mysql-cliente
    
    if [ $? -eq 0 ]; then
        echo "✅ MySQL iniciado!"
        echo ""
        echo "⏳ Aguardando MySQL inicializar (10 segundos)..."
        sleep 10
        echo "✅ MySQL pronto!"
    else
        echo "❌ Erro ao iniciar container"
        exit 1
    fi
else
    echo "📦 Criando novo container MySQL..."
    docker run -d \
      --name mysql-cliente \
      -e MYSQL_ROOT_PASSWORD=root \
      -e MYSQL_DATABASE=clientedb \
      -e MYSQL_USER=cliente \
      -e MYSQL_PASSWORD=cliente123 \
      -p 3306:3306 \
      mysql:9.5.0
    
    if [ $? -eq 0 ]; then
        echo "✅ Container MySQL criado e iniciado!"
        echo ""
        echo "⏳ Aguardando MySQL inicializar (30 segundos)..."
        sleep 30
        echo "✅ MySQL pronto!"
    else
        echo "❌ Erro ao criar container"
        exit 1
    fi
fi

echo ""
echo "📋 Informações:"
echo "   Host: localhost"
echo "   Porta: 3306"
echo "   Banco: clientedb"
echo "   Usuário root: root"
echo "   Senha root: root"
echo ""
echo "🔗 Testar: docker exec -it mysql-cliente mysql -u root -proot"
echo "📊 Ver logs: docker logs mysql-cliente"
echo "🛑 Parar: docker stop mysql-cliente"
echo ""

