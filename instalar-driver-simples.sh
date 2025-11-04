#!/bin/bash

# Script simplificado - não precisa definir WILDFLY_HOME
# Pergunta o caminho diretamente

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Configurando Driver MySQL no WildFly"
echo "========================================"
echo ""

# Verificar driver
if [ ! -f "$DRIVER_PATH" ]; then
    echo "❌ Driver não encontrado em: $DRIVER_PATH"
    exit 1
fi

echo "✅ Driver encontrado: $DRIVER_PATH"
echo ""

# Perguntar caminho do WildFly
echo "Por favor, informe o caminho COMPLETO do WildFly:"
echo "Exemplos:"
echo "  /opt/wildfly"
echo "  /Users/oliver/wildfly"
echo "  ~/wildfly"
echo "  /usr/local/wildfly"
echo ""
read -p "Caminho do WildFly: " WILDFLY_PATH

# Expandir ~
WILDFLY_PATH="${WILDFLY_PATH/#\~/$HOME}"

# Verificar se existe
if [ ! -d "$WILDFLY_PATH" ]; then
    echo "❌ Diretório não encontrado: $WILDFLY_PATH"
    exit 1
fi

if [ ! -f "$WILDFLY_PATH/bin/jboss-cli.sh" ]; then
    echo "❌ jboss-cli.sh não encontrado em: $WILDFLY_PATH/bin/"
    echo "   Verifique se o caminho está correto"
    exit 1
fi

echo "✅ WildFly encontrado: $WILDFLY_PATH"
echo ""

# Criar estrutura de módulo
echo "📦 Criando módulo MySQL..."
MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
mkdir -p "$MODULE_DIR"

# Copiar driver
cp "$DRIVER_PATH" "$MODULE_DIR/"
echo "✅ Driver copiado para: $MODULE_DIR"

# Criar module.xml
cat > "$MODULE_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="mysql-connector-j-9.5.0.jar"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

# Ajustar nome do arquivo no module.xml
DRIVER_FILE=$(basename "$DRIVER_PATH")
sed -i.bak "s/mysql-connector-j-9.5.0.jar/$DRIVER_FILE/g" "$MODULE_DIR/module.xml" 2>/dev/null || \
sed -i '' "s/mysql-connector-j-9.5.0.jar/$DRIVER_FILE/g" "$MODULE_DIR/module.xml" 2>/dev/null
rm -f "$MODULE_DIR/module.xml.bak" 2>/dev/null

echo "✅ module.xml criado"
echo ""

# Registrar driver
echo "🔌 Registrando driver JDBC..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

echo ""
echo "✅ Driver instalado e registrado!"
echo ""
echo "🎉 Configuração concluída!"
echo ""
echo "Agora você pode:"
echo "1. Acessar Admin Console: http://localhost:9990/console"
echo "2. Criar DataSource e selecionar driver 'mysql'"
echo ""

