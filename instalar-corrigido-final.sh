#!/bin/bash

# Script corrigido - remove sem propriedades e usa dependências corretas

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Instalando Driver MySQL no WildFly (Versão Corrigida)"
echo "========================================================="
echo "WildFly: $WILDFLY_PATH"
echo "Driver: $DRIVER_PATH"
echo ""

# Verificar WildFly
if [ ! -f "$WILDFLY_PATH/bin/jboss-cli.sh" ]; then
    echo "❌ WildFly não encontrado!"
    exit 1
fi

# Criar módulo
echo "📦 Criando módulo MySQL..."
MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
mkdir -p "$MODULE_DIR"

# Copiar driver
cp "$DRIVER_PATH" "$MODULE_DIR/"
DRIVER_FILE=$(basename "$DRIVER_PATH")
echo "✅ Driver copiado: $DRIVER_FILE"

# Criar module.xml com dependências corretas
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

echo "✅ module.xml criado com dependências corretas"
echo ""

# Verificar se module.xml foi criado corretamente
if [ ! -f "$MODULE_DIR/module.xml" ]; then
    echo "❌ Erro ao criar module.xml"
    exit 1
fi

echo "📄 Conteúdo do module.xml:"
cat "$MODULE_DIR/module.xml"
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
    echo ""
    echo "🎉 Configuração concluída!"
    echo ""
    echo "Agora você pode criar o DataSource no Admin Console!"
else
    echo ""
    echo "⚠️  Verifique se o módulo foi criado corretamente"
    echo "   Módulo em: $MODULE_DIR"
fi

