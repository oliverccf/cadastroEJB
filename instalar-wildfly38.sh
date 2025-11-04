#!/bin/bash

# Script para WildFly 38 - corrige problemas específicos desta versão

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Instalando Driver MySQL no WildFly 38"
echo "========================================="
echo ""

# Verificar WildFly
if [ ! -f "$WILDFLY_PATH/bin/jboss-cli.sh" ]; then
    echo "❌ WildFly não encontrado!"
    exit 1
fi

# Criar módulo
echo "📦 Criando módulo MySQL..."
MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
rm -rf "$MODULE_DIR"  # Limpar se existir
mkdir -p "$MODULE_DIR"

# Copiar driver
cp "$DRIVER_PATH" "$MODULE_DIR/"
DRIVER_FILE=$(basename "$DRIVER_PATH")
echo "✅ Driver copiado: $DRIVER_FILE"

# Criar module.xml - tentar sem dependências explícitas primeiro
cat > "$MODULE_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="$DRIVER_FILE"/>
    </resources>
</module>
EOF

echo "✅ module.xml criado (sem dependências explícitas)"
echo ""

# Registrar driver (sem propriedades no remove)
echo "🔌 Registrando driver JDBC..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:remove
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Driver instalado com sucesso!"
    echo "✅ Usando módulo sem dependências explícitas (WildFly 38 gerencia automaticamente)"
else
    echo ""
    echo "⚠️  Tentando com dependências explícitas..."
    
    # Criar module.xml com dependências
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
    
    echo "📄 module.xml atualizado com dependências"
    
    # Tentar novamente
    "$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:remove
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS
fi

echo ""
echo "🎉 Processo concluído!"
echo ""
echo "Verifique se o driver foi instalado:"
echo "  /Users/oliver/development/wildfly-38.0.0.Final/bin/jboss-cli.sh --connect"
echo "  /subsystem=datasources/jdbc-driver=mysql:read-resource"
echo ""

