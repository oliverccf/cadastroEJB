#!/bin/bash

# Script para corrigir driver MySQL no WildFly

WILDFLY_PATH="/Users/oliver/development/wildfly-38.0.0.Final"

echo "🔧 Corrigindo Driver MySQL no WildFly"
echo "======================================"
echo ""

# 1. Verificar se módulo existe
echo "1️⃣  Verificando módulo MySQL..."
if [ -d "$WILDFLY_PATH/modules/com/mysql/main" ]; then
    echo "   ✅ Módulo existe"
    echo "   📄 Conteúdo do módulo:"
    ls -la "$WILDFLY_PATH/modules/com/mysql/main/"
    echo ""
else
    echo "   ❌ Módulo não existe!"
    echo "   Execute: ./instalar-driver-funcionando.sh primeiro"
    exit 1
fi

# 2. Verificar se módulo jakarta.api existe
echo "2️⃣  Verificando módulo jakarta.api..."
if [ -d "$WILDFLY_PATH/modules/system/layers/base/jakarta/api/main" ]; then
    echo "   ✅ Módulo jakarta.api existe"
else
    echo "   ⚠️  Módulo jakarta.api não existe, criando..."
    mkdir -p "$WILDFLY_PATH/modules/system/layers/base/jakarta/api/main"
    cat > "$WILDFLY_PATH/modules/system/layers/base/jakarta/api/main/module.xml" <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="jakarta.api">
    <dependencies>
        <module name="javax.api"/>
    </dependencies>
</module>
EOF
    echo "   ✅ Módulo jakarta.api criado"
fi
echo ""

# 3. Verificar driver registrado
echo "3️⃣  Verificando driver registrado no WildFly..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS 2>&1 | grep -E "mysql|outcome|failure|driver-name"
/subsystem=datasources/jdbc-driver=mysql:read-resource
COMMANDS

echo ""
echo "4️⃣  Tentando remover e recriar driver..."
"$WILDFLY_PATH/bin/jboss-cli.sh" --connect <<COMMANDS
try {
    /subsystem=datasources/jdbc-driver=mysql:remove
    echo "Driver removido"
} catch (e) {
    echo "Driver não existe ou erro ao remover"
}
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
reload
quit
COMMANDS

echo ""
echo "✅ Processo concluído!"
echo ""
echo "🧪 Agora teste a conexão novamente no Admin Console"

