#!/bin/bash

# Script para configurar driver MySQL no WildFly
# Driver encontrado: bin/mysql-connector-j-9.5.0.jar

DRIVER_PATH="./bin/mysql-connector-j-9.5.0.jar"
DRIVER_FILE="mysql-connector-j-9.5.0.jar"

echo "=========================================="
echo "Configurando Driver MySQL no WildFly"
echo "=========================================="
echo ""

# Verificar se o driver existe
if [ ! -f "$DRIVER_PATH" ]; then
    echo "❌ Erro: Driver não encontrado em: $DRIVER_PATH"
    exit 1
fi

echo "✅ Driver encontrado: $DRIVER_PATH"
echo ""

# Perguntar caminho do WildFly se não estiver definido
if [ -z "$WILDFLY_HOME" ]; then
    echo "Por favor, informe o caminho do WildFly:"
    echo "Exemplo: /opt/wildfly ou /Users/oliver/wildfly"
    read -p "Caminho: " WILDFLY_HOME
fi

# Verificar se WildFly existe
if [ ! -d "$WILDFLY_HOME" ]; then
    echo "❌ Erro: WildFly não encontrado em: $WILDFLY_HOME"
    exit 1
fi

if [ ! -f "$WILDFLY_HOME/bin/jboss-cli.sh" ]; then
    echo "❌ Erro: jboss-cli.sh não encontrado. Verifique se o caminho está correto."
    exit 1
fi

echo "✅ WildFly encontrado: $WILDFLY_HOME"
echo ""

# Usar caminho absoluto do driver
ABSOLUTE_DRIVER_PATH=$(cd "$(dirname "$DRIVER_PATH")" && pwd)/$(basename "$DRIVER_PATH")
echo "📦 Caminho absoluto do driver: $ABSOLUTE_DRIVER_PATH"
echo ""

# Verificar se WildFly está rodando
echo "[1/3] Verificando se WildFly está rodando..."
if ! pgrep -f "wildfly\|jboss" > /dev/null; then
    echo "⚠️  WildFly não está rodando."
    echo "   Inicie o WildFly primeiro:"
    echo "   $WILDFLY_HOME/bin/standalone.sh"
    echo ""
    read -p "Deseja continuar mesmo assim? (s/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Ss]$ ]]; then
        exit 1
    fi
else
    echo "✅ WildFly está rodando"
fi
echo ""

# Instalar módulo MySQL
echo "[2/3] Instalando módulo MySQL..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF 2>&1
module add --name=com.mysql \
  --resources=$ABSOLUTE_DRIVER_PATH \
  --dependencies=jakarta.api,jakarta.transaction.api
EOF

if [ $? -eq 0 ]; then
    echo "✅ Módulo MySQL instalado com sucesso"
else
    echo "⚠️  Módulo pode já existir ou houve um aviso (continuando...)"
fi
echo ""

# Registrar driver JDBC
echo "[3/3] Registrando driver JDBC..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF 2>&1
/subsystem=datasources/jdbc-driver=mysql:remove(allow-resource-service-restart=true)
/subsystem=datasources/jdbc-driver=mysql:add( \
    driver-name=mysql, \
    driver-module-name=com.mysql, \
    driver-class-name=com.mysql.cj.jdbc.Driver)
EOF

if [ $? -eq 0 ]; then
    echo "✅ Driver JDBC registrado com sucesso"
else
    echo "⚠️  Pode ter ocorrido um erro ou driver já existe"
fi
echo ""

# Verificar instalação
echo "[Verificação] Verificando se driver foi instalado..."
$WILDFLY_HOME/bin/jboss-cli.sh --connect <<EOF 2>&1 | grep -A 5 "mysql"
/subsystem=datasources/jdbc-driver=mysql:read-resource
EOF

echo ""
echo "=========================================="
echo "✅ Configuração concluída!"
echo "=========================================="
echo ""
echo "Próximos passos:"
echo "1. Acesse o Admin Console: http://localhost:9990/console"
echo "2. Vá em: Configuration → Subsystems → Datasources & Drivers → Datasources"
echo "3. Clique em 'Add' → 'Datasource'"
echo "4. No campo 'Driver', selecione ou digite: mysql"
echo "5. Preencha os dados de conexão:"
echo "   - JNDI Name: java:jboss/datasources/mysqlDS"
echo "   - Connection URL: jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC"
echo "   - Username: root"
echo "   - Password: sua_senha"
echo ""
echo "O driver 'mysql' agora está disponível no Admin Console! 🎉"
echo ""

