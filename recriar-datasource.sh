#!/bin/bash

# Script para recriar DataSource após corrigir driver

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"

echo "🔧 Recriando DataSource MySqlDS"
echo "================================"
echo ""

echo "📋 Configurações:"
echo "   Name: MySqlDS"
echo "   JNDI: java:jboss/datasources/MySqlDS"
echo "   Driver: mysql"
echo "   URL: jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC"
echo "   User: root"
echo "   Password: root"
echo ""

read -p "Recriar DataSource agora? (s/n) " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Ss]$ ]]; then
    exit 0
fi

"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/data-source=MySqlDS:add( \
    jndi-name=java:jboss/datasources/MySqlDS, \
    driver-name=mysql, \
    connection-url=jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC, \
    user-name=root, \
    password=root, \
    jta=true, \
    enabled=true, \
    min-pool-size=5, \
    max-pool-size=20)

/subsystem=datasources/data-source=MySqlDS:test-connection-in-pool

reload
quit
COMMANDS

echo ""
echo "✅ DataSource recriado!"
echo ""
echo "🧪 Teste a conexão no Admin Console agora!"

