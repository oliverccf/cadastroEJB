#!/bin/bash

# Script simples para criar MySQL

# Limpar containers antigos
docker ps -a | grep mysql | awk '{print $1}' | xargs -r docker rm -f

# Criar novo container
docker run -d \
  --name mysql-cliente \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=clientedb \
  -e MYSQL_USER=cliente \
  -e MYSQL_PASSWORD=cliente123 \
  -p 3306:3306 \
  mysql:9.5.0

echo "✅ Container MySQL criado!"
echo "⏳ Aguarde 30-40 segundos para MySQL inicializar..."
echo ""
echo "Para ver logs: docker logs mysql-cliente"
echo "Para testar: docker exec -it mysql-cliente mysql -u root -proot -e 'SHOW DATABASES;'"

