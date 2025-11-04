#!/bin/bash

# Script simplificado para instalar driver MySQL no WildFly
# Usa o driver em: ./bin/mysql-connector-j-9.5.0.jar

# Caminho absoluto do driver
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Configurando Driver MySQL no WildFly"
echo "========================================"
echo ""
echo "Driver: $DRIVER_PATH"
echo ""

# Verificar se driver existe
if [ ! -f "$DRIVER_PATH" ]; then
    echo "❌ Erro: Driver não encontrado!"
    exit 1
fi

echo "✅ Driver encontrado!"
echo ""

# Perguntar caminho do WildFly
if [ -z "$WILDFLY_HOME" ]; then
    echo "Informe o caminho do WildFly:"
    echo "Exemplo: /opt/wildfly ou ~/wildfly ou /Users/oliver/wildfly"
    read -p "Caminho: " WILDFLY_HOME
fi

# Expandir ~ para home
WILDFLY_HOME="${WILDFLY_HOME/#\~/$HOME}"

# Verificar WildFly
if [ ! -f "$WILDFLY_HOME/bin/jboss-cli.sh" ]; then
    echo "❌ Erro: WildFly não encontrado em: $WILDFLY_HOME"
    exit 1
fi

echo "✅ WildFly: $WILDFLY_HOME"
echo ""

# Instalar módulo
echo "📦 Instalando módulo MySQL..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
module add --name=com.mysql --resources=$DRIVER_PATH --dependencies=jakarta.api,jakarta.transaction.api
EOF

echo ""

# Registrar driver
echo "🔌 Registrando driver JDBC..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
EOF

echo ""
echo "✅ Driver instalado com sucesso!"
echo ""
echo "Agora você pode:"
echo "1. Ir ao Admin Console: http://localhost:9990/console"
echo "2. Criar DataSource e selecionar driver 'mysql'"
echo ""

