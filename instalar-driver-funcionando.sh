#!/bin/bash

# Solução que FUNCIONA no WildFly 38
# Cria módulo jakarta.api e configura dependências corretas

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DRIVER_PATH="$SCRIPT_DIR/bin/mysql-connector-j-9.5.0.jar"

echo "🔧 Instalação Funcionando - Driver MySQL WildFly 38"
echo "===================================================="
echo ""

# 1. Criar módulo jakarta.api (que o driver espera)
echo "📦 Passo 1: Criando módulo jakarta.api..."
JAKARTA_API_DIR="$WILDFLY_PATH/modules/system/layers/base/jakarta/api/main"
mkdir -p "$JAKARTA_API_DIR"

if [ ! -f "$JAKARTA_API_DIR/module.xml" ]; then
    cat > "$JAKARTA_API_DIR/module.xml" <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="jakarta.api">
    <dependencies>
        <module name="javax.api"/>
    </dependencies>
</module>
EOF
    echo "✅ Módulo jakarta.api criado"
else
    echo "✅ Módulo jakarta.api já existe"
fi
echo ""

# 2. Criar módulo MySQL
echo "📦 Passo 2: Criando módulo MySQL..."
MODULE_DIR="$WILDFLY_PATH/modules/com/mysql/main"
rm -rf "$MODULE_DIR"
mkdir -p "$MODULE_DIR"

cp "$DRIVER_PATH" "$MODULE_DIR/"
DRIVER_FILE=$(basename "$DRIVER_PATH")

cat > "$MODULE_DIR/module.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="com.mysql">
    <resources>
        <resource-root path="$DRIVER_FILE"/>
    </resources>
    <dependencies>
        <module name="java.sql"/>
        <module name="jakarta.api"/>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

echo "✅ Módulo MySQL criado"
echo ""

# 3. Registrar driver
echo "🔌 Passo 3: Registrando driver JDBC..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

if [ $? -eq 0 ]; then
    echo ""
    echo "✅✅✅ SUCESSO! Driver instalado! ✅✅✅"
    echo ""
    echo "Agora você pode criar o DataSource no Admin Console!"
else
    echo ""
    echo "⚠️  Verifique se há erros acima"
fi

echo ""

