#!/bin/bash

# Script com caminho do WildFly já definido
# Ajuste o caminho se necessário

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Instalando Driver MySQL no WildFly"
echo "======================================"
echo "WildFly: $WILDFLY_PATH"
echo "Driver: $DRIVER_PATH"
echo ""

# Verificar WildFly
if [ ! -f "$WILDFLY_PATH/bin/jboss-cli.sh" ]; then
    echo "❌ WildFly não encontrado em: $WILDFLY_PATH"
    echo "   Ajuste o caminho no script se necessário"
    exit 1
fi

# Criar módulo
echo "📦 Criando módulo MySQL..."
MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
mkdir -p "$MODULE_DIR"

# Copiar driver
cp "$DRIVER_PATH" "$MODULE_DIR/"
DRIVER_FILE=$(basename "$DRIVER_PATH")

# Criar module.xml
cat > "$MODULE_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="$DRIVER_FILE"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

echo "✅ Módulo criado"
echo ""

# Registrar driver
echo "🔌 Registrando driver..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

echo ""
echo "✅ Driver instalado com sucesso!"
echo ""

