#!/bin/bash

# Script final para WildFly 38 - adiciona dependências Jakarta corretas

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Instalando Driver MySQL no WildFly 38 (Solução Final)"
echo "========================================================="
echo ""

# Verificar WildFly
if [ ! -f "$WILDFLY_PATH/bin/jboss-cli.sh" ]; then
    echo "❌ WildFly não encontrado!"
    exit 1
fi

# Criar módulo
echo "📦 Criando módulo MySQL..."
MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
rm -rf "$MODULE_DIR"
mkdir -p "$MODULE_DIR"

# Copiar driver
cp "$DRIVER_PATH" "$MODULE_DIR/"
DRIVER_FILE=$(basename "$DRIVER_PATH")
echo "✅ Driver copiado: $DRIVER_FILE"

# Criar module.xml com dependências Jakarta para WildFly 38
cat > "$MODULE_DIR/module.xml" <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="mysql-connector-j-9.5.0.jar"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="jakarta.api"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

# Ajustar nome do arquivo
sed -i.bak "s/mysql-connector-j-9.5.0.jar/$DRIVER_FILE/g" "$MODULE_DIR/module.xml" 2>/dev/null || \
sed -i '' "s/mysql-connector-j-9.5.0.jar/$DRIVER_FILE/g" "$MODULE_DIR/module.xml" 2>/dev/null
rm -f "$MODULE_DIR/module.xml.bak" 2>/dev/null

echo "✅ module.xml criado com dependências Jakarta e Javax"
echo ""

# Verificar módulos disponíveis
echo "🔍 Verificando módulos disponíveis..."
JAKARTA_API=$(find "$WILDFLY_PATH/modules/system/layers/base/jakarta" -maxdepth 1 -type d -name "*api*" 2>/dev/null | head -1)
if [ -n "$JAKARTA_API" ]; then
    echo "✅ Módulo Jakarta encontrado: $JAKARTA_API"
    # Ler o module.xml do jakarta para ver o nome correto
    if [ -f "$JAKARTA_API/main/module.xml" ]; then
        MODULE_NAME=$(grep -o 'name="[^"]*"' "$JAKARTA_API/main/module.xml" | head -1 | cut -d'"' -f2)
        echo "   Nome do módulo: $MODULE_NAME"
        
        # Atualizar module.xml com nome correto
        if [ -n "$MODULE_NAME" ]; then
            cat > "$MODULE_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="$DRIVER_FILE"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="$MODULE_NAME"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF
            echo "✅ module.xml atualizado com módulo correto: $MODULE_NAME"
        fi
    fi
fi
echo ""

# Mostrar module.xml final
echo "📄 module.xml final:"
cat "$MODULE_DIR/module.xml"
echo ""

# Registrar driver (sem tentar remover primeiro - pode não existir)
echo "🔌 Registrando driver JDBC..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
try {
    /subsystem=datasources/jdbc-driver=mysql:remove
} catch (e) {
    echo "Driver não existe ainda, continuando..."
}
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Driver instalado com sucesso!"
else
    echo ""
    echo "⚠️  Erro ao registrar driver"
    echo "   Verifique o module.xml em: $MODULE_DIR"
fi

echo ""
echo "🎉 Processo concluído!"
echo ""

