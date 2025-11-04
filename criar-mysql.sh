#!/bin/bash

# Script para criar MySQL corretamente, removendo containers antigos

echo "🐬 Criando MySQL no Docker"
echo "==========================="
echo ""

# Remover containers antigos que falharam
echo "🧹 Limpando containers antigos..."
docker ps -a | grep mysql | awk '{print $1}' | xargs -r docker rm -f 2>/dev/null
echo "✅ Limpeza concluída"
echo ""

# Criar novo container
echo "📦 Criando container MySQL..."
docker run -d \
  --name mysql-cliente \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=clientedb \
  -e MYSQL_USER=cliente \
  -e MYSQL_PASSWORD=cliente123 \
  -p 3306:3306 \
  mysql:9.5.0

if [ $? -eq 0 ]; then
    echo "✅ Container criado!"
    echo ""
    echo "⏳ Aguardando MySQL inicializar (35 segundos)..."
    echo "   (Isso é normal na primeira vez)"
    
    for i in {30..1}; do
        echo -ne "\r   Aguardando... $i segundos restantes"
        sleep 1
    done
    echo -e "\r   ✅ Pronto!                        "
    echo ""
    
    # Verificar se está rodando
    if docker ps | grep -q mysql-cliente; then
        echo "✅ MySQL está rodando!"
        echo ""
        echo "📋 Informações:"
        echo "   Host: localhost"
        echo "   Porta: 3306"
        echo "   Banco: clientedb"
        echo "   Usuário: root"
        echo "   Senha: root"
        echo ""
        echo "🔍 Ver logs: docker logs mysql-cliente"
        echo "🔗 Testar: docker exec -it mysql-cliente mysql -u root -proot -e 'SHOW DATABASES;'"
    else
        echo "⚠️  Container não está rodando. Verificando logs..."
        docker logs mysql-cliente --tail 20
    fi
else
    echo "❌ Erro ao criar container"
    echo ""
    echo "Verifique se:"
    echo "  - Docker está rodando"
    echo "  - Porta 3306 não está em uso"
    echo "  - Tem espaço em disco suficiente"
    exit 1
fi

echo ""

