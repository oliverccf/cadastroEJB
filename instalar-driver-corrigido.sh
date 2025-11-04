#!/bin/bash

# Script corrigido para instalar driver MySQL no WildFly
# Corrige erro de dependências de módulos

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Configurando Driver MySQL no WildFly (Versão Corrigida)"
echo "=========================================================="
echo ""

# Verificar se driver existe
if [ ! -f "$DRIVER_PATH" ]; then
    echo "❌ Erro: Driver não encontrado!"
    exit 1
fi

echo "✅ Driver: $DRIVER_PATH"
echo ""

# Perguntar caminho do WildFly
if [ -z "$WILDFLY_HOME" ]; then
    echo "Informe o caminho do WildFly:"
    read -p "Caminho: " WILDFLY_HOME
fi

WILDFLY_HOME="${WILDFLY_HOME/#\~/$HOME}"

if [ ! -f "$WILDFLY_HOME/bin/jboss-cli.sh" ]; then
    echo "❌ Erro: WildFly não encontrado!"
    exit 1
fi

echo "✅ WildFly: $WILDFLY_HOME"
echo ""

# Opção 1: Instalar sem dependências explícitas (WildFly gerencia automaticamente)
echo "📦 Opção 1: Instalando módulo sem dependências explícitas..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
module add --name=com.mysql --resources=$DRIVER_PATH
EOF

if [ $? -eq 0 ]; then
    echo "✅ Módulo instalado!"
    
    # Registrar driver
    echo "🔌 Registrando driver JDBC..."
    $WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
EOF
    
    if [ $? -eq 0 ]; then
        echo "✅ Driver registrado com sucesso!"
        echo ""
        echo "🎉 Configuração concluída!"
        exit 0
    fi
else
    echo "⚠️  Tentando alternativa..."
fi

echo ""

# Opção 2: Criar module.xml manualmente
echo "📦 Opção 2: Criando módulo manualmente..."
MODULE_DIR="$WILDFLY_HOME/modules/com/mysql/main"

mkdir -p "$MODULE_DIR"

# Copiar driver
cp "$DRIVER_PATH" "$MODULE_DIR/"

# Criar module.xml
cat > "$MODULE_DIR/module.xml" <<'XML'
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
XML

# Atualizar nome do arquivo no module.xml se necessário
DRIVER_FILE=$(basename "$DRIVER_PATH")
sed -i.bak "s/mysql-connector-j-9.5.0.jar/$DRIVER_FILE/g" "$MODULE_DIR/module.xml"
rm -f "$MODULE_DIR/module.xml.bak"

echo "✅ Módulo criado em: $MODULE_DIR"
echo ""

# Registrar driver
echo "🔌 Registrando driver JDBC..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
EOF

echo ""
echo "✅ Driver registrado!"
echo ""
echo "🎉 Configuração concluída!"
echo ""
echo "Agora você pode criar o DataSource no Admin Console!"
echo ""

