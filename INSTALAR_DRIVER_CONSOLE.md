# Instalar Driver MySQL via Admin Console WildFly

## 🎯 Guia Passo a Passo

### Passo 1: Acessar Admin Console

1. Abra seu navegador
2. Acesse: `http://localhost:9990/console`
3. Faça login (usuário/senha configurados no WildFly)

### Passo 2: Navegar para Drivers

1. No menu lateral esquerdo, clique em **Configuration**
2. Expanda **Subsystems**
3. Expanda **Datasources & Drivers**
4. Clique em **Drivers**

### Passo 3: Adicionar Driver

Você tem duas opções:

#### Opção A: Adicionar Driver JAR (Recomendado)

1. Clique no botão **Add** (canto superior direito)
2. Selecione **JDBC Driver**
3. Preencha o formulário:

   **Driver Details:**
   - **Driver Name**: `mysql`
   - **Driver Class Name**: `com.mysql.cj.jdbc.Driver`
   - **Driver Module**: (deixe em branco se for usar JAR)
   - **Driver JAR File**: Clique em **Browse** e selecione o arquivo `mysql-connector-j-9.1.0.jar`
     - Você precisa ter baixado o driver previamente
     - Localize o arquivo `.jar` do MySQL Connector/J
   
4. Clique em **Next**
5. Revisar configuração e clicar em **Finish**

#### Opção B: Usar Driver Module (Alternativa)

Se você já instalou o driver como módulo via CLI, você pode referenciá-lo:

1. Clique em **Add** → **JDBC Driver**
2. Preencha:
   - **Driver Name**: `mysql`
   - **Driver Class Name**: `com.mysql.cj.jdbc.Driver`
   - **Driver Module**: `com.mysql`
   - **Driver JAR File**: (deixe em branco)
3. Clique em **Next** → **Finish**

### Passo 4: Verificar Instalação

1. Na lista de **Drivers**, você deve ver o driver `mysql` listado
2. O status deve mostrar como ativo/instalado

### Passo 5: Agora Criar o DataSource

Agora que o driver está instalado:

1. Vá para **Configuration** → **Subsystems** → **Datasources & Drivers** → **Datasources**
2. Clique em **Add** → **Datasource**
3. Preencha:
   - **Name**: `mysqlDS`
   - **JNDI Name**: `java:jboss/datasources/mysqlDS`
   - **Driver**: Agora você pode selecionar `mysql` do dropdown! ✅
   - Clique em **Next**
4. Preencha conexão:
   - **Connection URL**: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
   - **Username**: `root`
   - **Password**: sua senha do MySQL
   - Clique em **Next**
5. Teste a conexão:
   - Clique em **Test Connection**
   - Se aparecer "Successfully tested connection", clique em **Finish**

## ⚠️ Problemas Comuns

### Erro: "No file selected" ou erro ao fazer upload

**Solução:**
- Certifique-se de que o arquivo JAR do driver está acessível
- Tente fazer upload novamente
- Verifique se o arquivo não está corrompido

### Erro: "Driver class not found"

**Solução:**
- Verifique se a classe está correta: `com.mysql.cj.jdbc.Driver`
- Para versões antigas do MySQL, pode ser: `com.mysql.jdbc.Driver`
- Certifique-se de que o JAR contém a classe

### Driver não aparece na lista

**Solução:**
1. Recarregue a página do Admin Console
2. Verifique se o driver foi realmente adicionado
3. Tente adicionar novamente

### Não consigo fazer upload do arquivo

**Alternativa:**
- Use a opção **Driver Module** se você já instalou via CLI
- Ou instale via CLI primeiro (mais confiável)

## 📝 Resumo Visual

```
Admin Console
    ↓
Configuration → Subsystems → Datasources & Drivers → Drivers
    ↓
Add → JDBC Driver
    ↓
Preencher formulário:
  - Driver Name: mysql
  - Driver Class: com.mysql.cj.jdbc.Driver
  - Upload JAR ou usar Module
    ↓
Finish
    ↓
Driver instalado! ✅
    ↓
Agora pode criar DataSource usando este driver
```

## 🚀 Dica: Baixar Driver MySQL

Se você não tem o driver ainda:

1. Acesse: https://dev.mysql.com/downloads/connector/j/
2. Baixe a versão mais recente (Platform Independent - ZIP)
3. Extraia e use o arquivo `.jar` dentro
4. Faça upload deste JAR no Admin Console

## ✅ Checklist

- [ ] Driver MySQL baixado
- [ ] Admin Console acessível
- [ ] Driver adicionado via Console
- [ ] Driver aparece na lista
- [ ] DataSource pode usar o driver sem erro

## 💡 Alternativa Mais Rápida

Se tiver problemas com a interface, a forma mais rápida e confiável é via CLI:

```bash
./wildfly/bin/jboss-cli.sh --connect
module add --name=com.mysql --resources=/caminho/mysql-connector-j-9.1.0.jar --dependencies=jakarta.api,jakarta.transaction.api
/subsystem=datasources/jdbc-driver=mysql:add(driver-name=mysql,driver-module-name=com.mysql,driver-class-name=com.mysql.cj.jdbc.Driver)
quit
```

Depois disso, o driver aparecerá automaticamente no Admin Console para usar no DataSource.

