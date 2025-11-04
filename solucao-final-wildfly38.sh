#!/bin/bash

# Solução FINAL para WildFly 38 - adiciona módulos Jakarta corretos

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Instalação Final - Driver MySQL WildFly 38"
echo "=============================================="
echo ""

MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
rm -rf "$MODULE_DIR"
mkdir -p "$MODULE_DIR"

cp "$DRIVER_PATH" "$MODULE_DIR/"
DRIVER_FILE=$(basename "$DRIVER_PATH")

# Criar module.xml com MÚLTIPLOS módulos Jakarta (WildFly 38)
cat > "$MODULE_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="$DRIVER_FILE"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="jakarta.enterprise"/>
        <module name="jakarta.inject"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

echo "✅ Módulo criado com dependências Jakarta Enterprise"
echo ""

# Tentar registrar
echo "🔌 Registrando driver..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
try {
    /subsystem=datasources/jdbc-driver=mysql:remove
} catch (e) {
    echo "Driver não existe, continuando..."
}
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

# Se falhar, tentar criar módulo jakarta.api manualmente
if [ $? -ne 0 ]; then
    echo ""
    echo "⚠️  Primeira tentativa falhou. Criando módulo jakarta.api..."
    
    JAKARTA_API_DIR="$WILDFLY_PATH/modules/system/layers/base/jakarta/api/main"
    if [ ! -f "$JAKARTA_API_DIR/module.xml" ]; then
        mkdir -p "$JAKARTA_API_DIR"
        cat > "$JAKARTA_API_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="jakarta.api">
    <dependencies>
        <module name="javax.api"/>
    </dependencies>
</module>
EOF
        echo "✅ Módulo jakarta.api criado"
    fi
    
    # Tentar novamente
    "$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS
fi

echo ""
echo "✅ Processo concluído!"
echo ""
echo "Verifique:"
echo "  $WILDFLY_PATH/bin/jboss-cli.sh --connect"
echo "  /subsystem=datasources/jdbc-driver=mysql:read-resource"
echo ""

