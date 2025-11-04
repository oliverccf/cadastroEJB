#!/bin/bash

# Script para criar e iniciar container MySQL com configuração para ClienteEJB

echo "🐬 Configurando MySQL Docker para ClienteEJB"
echo "============================================="
echo ""

# Parar e remover container existente se houver
echo "🛑 Parando container MySQL existente (se houver)..."
docker stop mysql-cliente 2>/dev/null
docker rm mysql-cliente 2>/dev/null

# Criar e iniciar container MySQL
echo "🚀 Criando container MySQL..."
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
    
    echo ""
    echo "✅ MySQL está pronto!"
    echo ""
    echo "📋 Informações de Conexão:"
    echo "   Host: localhost"
    echo "   Porta: 3306"
    echo "   Banco: clientedb"
    echo "   Usuário root: root"
    echo "   Senha root: root"
    echo "   Usuário: cliente"
    echo "   Senha: cliente123"
    echo ""
    echo "🔗 Testar conexão:"
    echo "   mysql -h localhost -P 3306 -u root -proot"
    echo ""
    echo "📝 Para ver logs:"
    echo "   docker logs mysql-cliente"
    echo ""
    echo "🛑 Para parar:"
    echo "   docker stop mysql-cliente"
    echo ""
    echo "▶️  Para iniciar novamente:"
    echo "   docker start mysql-cliente"
else
    echo "❌ Erro ao criar container MySQL"
    exit 1
fi

