#!/bin/bash

# Script rápido para instalar driver MySQL no WildFly
# Uso: ./instalar-driver-wildfly.sh /caminho/para/mysql-connector-j-9.1.0.jar

if [ -z "$1" ]; then
    echo "❌ Erro: Forneça o caminho do driver MySQL"
    echo "Uso: ./instalar-driver-wildfly.sh /caminho/para/mysql-connector-j-9.1.0.jar"
    exit 1
fi

DRIVER_PATH="$1"
WILDFLY_HOME="${WILDFLY_HOME:-$HOME/wildfly}"

if [ ! -f "$DRIVER_PATH" ]; then
    echo "❌ Arquivo não encontrado: $DRIVER_PATH"
    exit 1
fi

echo "🔧 Instalando driver MySQL no WildFly..."
echo "Driver: $DRIVER_PATH"
echo ""

# Instalar módulo
echo "[1/2] Instalando módulo MySQL..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
module add --name=com.mysql \
  --resources=$DRIVER_PATH \
  --dependencies=jakarta.api,jakarta.transaction.api
EOF

if [ $? -ne 0 ]; then
    echo "⚠️  Módulo pode já existir, continuando..."
fi

# Registrar driver
echo ""
echo "[2/2] Registrando driver JDBC..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add( \
    driver-name=mysql, \
    driver-module-name=com.mysql, \
    driver-class-name=com.mysql.cj.jdbc.Driver)
EOF

echo ""
echo "✅ Driver instalado com sucesso!"
echo ""
echo "Agora você pode:"
echo "1. Voltar ao Admin Console"
echo "2. Criar o DataSource"
echo "3. Selecionar 'mysql' como Driver Name"
echo ""

