# Como Usar a Coleção Postman - ClienteEJB API

## 📥 Importar Coleção

1. Abra o Postman
2. Clique em **Import** (canto superior esquerdo)
3. Arraste o arquivo `ClienteEJB.postman_collection.json` ou clique em **Upload Files**
4. A coleção será importada com todos os endpoints

## 🔧 Configurar Variáveis

A coleção já vem com variáveis pré-configuradas:

- **base_url**: `http://localhost:8080/ClienteEJB-1.0-SNAPSHOT`
- **cliente_id**: `1` (ajuste conforme necessário)
- **endereco_id**: `1`
- **telefone_id**: `1`
- **cpf**: `123.456.789-00`
- **nome**: `João`

### Para editar variáveis:

1. Clique com botão direito na coleção
2. Selecione **Edit**
3. Vá na aba **Variables**
4. Ajuste os valores conforme necessário

## 🚀 Fluxo de Teste Recomendado

### 1. Criar Cliente Completo

**Request**: `POST /api/clientes`

**Body** (exemplo já configurado):
```json
{
    "nome": "João Silva",
    "cpf": "123.456.789-00",
    "email": "joao.silva@email.com",
    "enderecos": [
        {
            "logradouro": "Rua das Flores",
            "numero": "123",
            "complemento": "Apto 101",
            "bairro": "Centro",
            "cidade": "São Paulo",
            "estado": "SP",
            "cep": "01234-567",
            "tipoEndereco": "RESIDENCIAL"
        }
    ],
    "telefones": [
        {
            "ddd": "11",
            "numero": "98765-4321",
            "tipoTelefone": "CELULAR"
        }
    ]
}
```

**Resposta esperada**: Status 201 Created com o cliente criado (incluindo ID)

**⚠️ Importante**: Copie o `id` do cliente da resposta e atualize a variável `cliente_id` na coleção!

### 2. Listar Todos os Clientes

**Request**: `GET /api/clientes`

**Resposta esperada**: Status 200 OK com array de clientes

### 3. Buscar Cliente por ID

**Request**: `GET /api/clientes/{{cliente_id}}`

**Resposta esperada**: Status 200 OK com dados do cliente

### 4. Adicionar Endereço

**Request**: `POST /api/clientes/{{cliente_id}}/enderecos`

**Body**:
```json
{
    "logradouro": "Av. Paulista",
    "numero": "1000",
    "complemento": "Sala 501",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01310-100",
    "tipoEndereco": "COMERCIAL"
}
```

**Resposta esperada**: Status 201 Created com o endereço criado

### 5. Adicionar Telefone

**Request**: `POST /api/clientes/{{cliente_id}}/telefones`

**Body**:
```json
{
    "ddd": "11",
    "numero": "99999-8888",
    "tipoTelefone": "CELULAR"
}
```

**Resposta esperada**: Status 201 Created com o telefone criado

### 6. Atualizar Cliente

**Request**: `PUT /api/clientes/{{cliente_id}}`

**Body**:
```json
{
    "id": 1,
    "nome": "João Silva Atualizado",
    "cpf": "123.456.789-00",
    "email": "joao.silva.novo@email.com"
}
```

**Resposta esperada**: Status 200 OK com cliente atualizado

### 7. Buscar por Nome

**Request**: `GET /api/clientes/buscar?nome=João`

**Resposta esperada**: Status 200 OK com array de clientes que contêm "João" no nome

### 8. Remover Endereço

**Request**: `DELETE /api/clientes/{{cliente_id}}/enderecos/{{endereco_id}}`

**Resposta esperada**: Status 204 No Content

### 9. Remover Telefone

**Request**: `DELETE /api/clientes/{{cliente_id}}/telefones/{{telefone_id}}`

**Resposta esperada**: Status 204 No Content

### 10. Remover Cliente

**Request**: `DELETE /api/clientes/{{cliente_id}}`

**Resposta esperada**: Status 204 No Content

## 📋 Endpoints Disponíveis

### Clientes
- ✅ `GET /api/clientes` - Listar todos
- ✅ `GET /api/clientes/{id}` - Buscar por ID
- ✅ `GET /api/clientes/cpf/{cpf}` - Buscar por CPF
- ✅ `GET /api/clientes/buscar?nome={nome}` - Buscar por nome
- ✅ `POST /api/clientes` - Criar cliente
- ✅ `PUT /api/clientes/{id}` - Atualizar cliente
- ✅ `DELETE /api/clientes/{id}` - Remover cliente

### Endereços
- ✅ `POST /api/clientes/{clienteId}/enderecos` - Adicionar endereço
- ✅ `DELETE /api/clientes/{clienteId}/enderecos/{enderecoId}` - Remover endereço

### Telefones
- ✅ `POST /api/clientes/{clienteId}/telefones` - Adicionar telefone
- ✅ `DELETE /api/clientes/{clienteId}/telefones/{telefoneId}` - Remover telefone

### Monitoramento
- ✅ `GET /api/pool-monitor` - Informações do pool
- ✅ `GET /api/pool-monitor/info` - Informações sobre pooling

## ⚠️ Códigos de Resposta

- **200 OK**: Sucesso (GET, PUT)
- **201 Created**: Recurso criado (POST)
- **204 No Content**: Sucesso sem conteúdo (DELETE)
- **400 Bad Request**: Erro de validação ou dados inválidos
- **404 Not Found**: Recurso não encontrado
- **500 Internal Server Error**: Erro no servidor

## 💡 Dicas

1. **Sempre atualize as variáveis** após criar recursos (cliente_id, endereco_id, etc.)
2. **Use o ambiente** para diferentes ambientes (dev, prod)
3. **Teste a validação** tentando criar cliente sem CPF ou nome
4. **Verifique transações** - se criar cliente com endereço e telefone, todos devem ser salvos ou nenhum (rollback em caso de erro)

## 🔍 Exemplo de Resposta de Sucesso

**Criar Cliente (POST /api/clientes)**:
```json
{
    "id": 1,
    "nome": "João Silva",
    "cpf": "123.456.789-00",
    "email": "joao.silva@email.com",
    "dataCadastro": "2025-11-03T23:07:45",
    "enderecos": [
        {
            "id": 1,
            "logradouro": "Rua das Flores",
            "numero": "123",
            "cidade": "São Paulo",
            "estado": "SP",
            "cep": "01234-567"
        }
    ],
    "telefones": [
        {
            "id": 1,
            "ddd": "11",
            "numero": "98765-4321",
            "tipoTelefone": "CELULAR"
        }
    ]
}
```

## 🎯 Pronto para Testar!

Importe a coleção e comece a testar! 🚀

