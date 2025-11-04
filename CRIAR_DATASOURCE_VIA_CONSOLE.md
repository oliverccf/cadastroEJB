# Criar DataSource via Admin Console (Recomendado)

## ✅ Correções Aplicadas

1. ✅ Módulo MySQL atualizado com dependências corretas
2. ✅ Módulo jakarta.api criado
3. ✅ Driver MySQL registrado
4. ✅ DataSource antigo removido

## 🚀 Criar DataSource no Admin Console

Agora que o driver está corrigido, crie o DataSource via Admin Console:

1. **Acesse**: http://localhost:9990/console
2. **Vá em**: Configuration → Subsystems → Datasources & Drivers → Datasources
3. **Clique**: Add → Datasource
4. **Preencha**:
   - **Name**: `MySqlDS`
   - **JNDI Name**: `java:jboss/datasources/MySqlDS`
   - **Driver**: Selecione `mysql` do dropdown
   - **Next**
5. **Configuração de Conexão**:
   - **Connection URL**: `jdbc:mysql://localhost:3306/clientedb?useSSL=false&serverTimezone=UTC`
   - **Username**: `root`
   - **Password**: `root`
   - **Next**
6. **Test Connection**: 
   - Clique em **Test Connection**
   - Deve funcionar agora! ✅

## ✅ O que foi corrigido

- ✅ Módulo MySQL agora tem dependências: `jakarta.api`, `javax.api`, `javax.transaction.api`
- ✅ Módulo `jakarta.api` criado (que o driver MySQL 9.5 requer)
- ✅ Driver registrado corretamente

## 🧪 Testar

Depois de criar o DataSource, teste a conexão. Deve funcionar agora!

