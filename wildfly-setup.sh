#!/bin/bash

# Script de configuração JTA para WildFly
# Uso: ./wildfly-setup.sh

WILDFLY_HOME="${WILDFLY_HOME:-/opt/wildfly}"
MYSQL_DRIVER_PATH="${MYSQL_DRIVER_PATH:-./mysql-connector-j-9.1.0.jar}"
DB_NAME="clientedb"
DB_USER="root"
DB_PASSWORD=""
DB_HOST="localhost"
DB_PORT="3306"

echo "=========================================="
echo "Configuração JTA WildFly - ClienteEJB"
echo "=========================================="
echo ""

# Verificar se WildFly está rodando
echo "[1/6] Verificando WildFly..."
if ! pgrep -f "wildfly" > /dev/null; then
    echo "⚠️  WildFly não está rodando. Inicie o WildFly primeiro:"
    echo "   $WILDFLY_HOME/bin/standalone.sh"
    exit 1
fi
echo "✅ WildFly está rodando"
echo ""

# Verificar driver MySQL
echo "[2/6] Verificando driver MySQL..."
if [ ! -f "$MYSQL_DRIVER_PATH" ]; then
    echo "❌ Driver MySQL não encontrado em: $MYSQL_DRIVER_PATH"
    echo "   Baixe de: https://dev.mysql.com/downloads/connector/j/"
    exit 1
fi
echo "✅ Driver MySQL encontrado: $MYSQL_DRIVER_PATH"
echo ""

# Instalar módulo MySQL
echo "[3/6] Instalando módulo MySQL..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
module add --name=com.mysql \
  --resources=$MYSQL_DRIVER_PATH \
  --dependencies=jakarta.api,jakarta.transaction.api
EOF

if [ $? -eq 0 ]; then
    echo "✅ Módulo MySQL instalado"
else
    echo "⚠️  Módulo pode já existir ou erro na instalação"
fi
echo ""

# Registrar driver JDBC
echo "[4/6] Registrando driver JDBC..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/jdbc-driver=mysql:remove
/subsystem=datasources/jdbc-driver=mysql:add( \
    driver-name=mysql, \
    driver-module-name=com.mysql, \
    driver-class-name=com.mysql.cj.jdbc.Driver)
EOF

if [ $? -eq 0 ]; then
    echo "✅ Driver JDBC registrado"
else
    echo "⚠️  Erro ao registrar driver (pode já existir)"
fi
echo ""

# Criar DataSource
echo "[5/6] Criando DataSource JTA..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/data-source=mysqlDS:remove
/subsystem=datasources/data-source=mysqlDS:add( \
    jndi-name=java:jboss/datasources/mysqlDS, \
    driver-name=mysql, \
    connection-url=jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?useSSL=false&serverTimezone=UTC, \
    user-name=${DB_USER}, \
    password=${DB_PASSWORD}, \
    jta=true, \
    enabled=true, \
    min-pool-size=5, \
    max-pool-size=20)
EOF

if [ $? -eq 0 ]; then
    echo "✅ DataSource criado"
else
    echo "⚠️  Erro ao criar DataSource (pode já existir)"
fi
echo ""

# Testar conexão
echo "[6/6] Testando conexão..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/data-source=mysqlDS:test-connection-in-pool
EOF

if [ $? -eq 0 ]; then
    echo "✅ Conexão testada com sucesso!"
else
    echo "❌ Erro ao testar conexão"
    echo "   Verifique:"
    echo "   - MySQL está rodando"
    echo "   - Banco '$DB_NAME' existe"
    echo "   - Credenciais estão corretas (user: $DB_USER)"
fi
echo ""

echo "=========================================="
echo "Configuração concluída!"
echo "=========================================="
echo ""
echo "Próximos passos:"
echo "1. Atualize persistence.xml com:"
echo "   <jta-data-source>java:jboss/datasources/mysqlDS</jta-data-source>"
echo ""
echo "2. Crie o banco de dados:"
echo "   mysql -u $DB_USER -p -e 'CREATE DATABASE IF NOT EXISTS $DB_NAME;'"
echo ""
echo "3. Faça deploy da aplicação:"
echo "   cp target/ClienteEJB-1.0-SNAPSHOT.war $WILDFLY_HOME/standalone/deployments/"
echo ""

