# Exemplos de Testes no Postman

## 🎯 Cenários de Teste Completos

### Cenário 1: Criar Cliente Completo

**1. Criar Cliente com Múltiplos Endereços e Telefones**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes
Content-Type: application/json

{
    "nome": "Maria Santos",
    "cpf": "987.654.321-00",
    "email": "maria.santos@email.com",
    "enderecos": [
        {
            "logradouro": "Rua Principal",
            "numero": "456",
            "bairro": "Jardim",
            "cidade": "Rio de Janeiro",
            "estado": "RJ",
            "cep": "20000-000",
            "tipoEndereco": "RESIDENCIAL"
        },
        {
            "logradouro": "Av. Atlântica",
            "numero": "100",
            "bairro": "Copacabana",
            "cidade": "Rio de Janeiro",
            "estado": "RJ",
            "cep": "22000-000",
            "tipoEndereco": "COMERCIAL"
        }
    ],
    "telefones": [
        {
            "ddd": "21",
            "numero": "99999-7777",
            "tipoTelefone": "CELULAR"
        },
        {
            "ddd": "21",
            "numero": "3234-5678",
            "tipoTelefone": "RESIDENCIAL"
        },
        {
            "ddd": "21",
            "numero": "3234-9999",
            "tipoTelefone": "COMERCIAL"
        }
    ]
}
```

**Resposta esperada**: Cliente criado com 2 endereços e 3 telefones

---

### Cenário 2: Validações

**2.1. Tentar Criar Cliente sem Nome (deve falhar)**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes
Content-Type: application/json

{
    "cpf": "111.222.333-44",
    "email": "teste@email.com"
}
```

**Resposta esperada**: 400 Bad Request com mensagem de validação

**2.2. Tentar Criar Cliente sem CPF (deve falhar)**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes
Content-Type: application/json

{
    "nome": "Teste",
    "email": "teste@email.com"
}
```

**Resposta esperada**: 400 Bad Request

**2.3. Tentar Criar Cliente com CPF Duplicado (deve falhar)**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes
Content-Type: application/json

{
    "nome": "Outro Cliente",
    "cpf": "123.456.789-00",
    "email": "outro@email.com"
}
```

**Resposta esperada**: 400 Bad Request - "Cliente com CPF ... já existe"

---

### Cenário 3: Buscas

**3.1. Listar Todos os Clientes**

```
GET http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes
Accept: application/json
```

**3.2. Buscar por ID**

```
GET http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/1
Accept: application/json
```

**3.3. Buscar por CPF**

```
GET http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/cpf/123.456.789-00
Accept: application/json
```

**3.4. Buscar por Nome (parcial)**

```
GET http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/buscar?nome=João
Accept: application/json
```

---

### Cenário 4: Gerenciar Endereços

**4.1. Adicionar Endereço a Cliente Existente**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/1/enderecos
Content-Type: application/json

{
    "logradouro": "Rua Nova",
    "numero": "999",
    "bairro": "Centro",
    "cidade": "Belo Horizonte",
    "estado": "MG",
    "cep": "30000-000",
    "tipoEndereco": "COBRANCA"
}
```

**4.2. Remover Endereço**

```
DELETE http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/1/enderecos/2
```

---

### Cenário 5: Gerenciar Telefones

**5.1. Adicionar Telefone**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/1/telefones
Content-Type: application/json

{
    "ddd": "11",
    "numero": "88888-7777",
    "tipoTelefone": "CELULAR"
}
```

**5.2. Remover Telefone**

```
DELETE http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/1/telefones/2
```

---

### Cenário 6: Atualizar Cliente

**6.1. Atualizar Dados do Cliente**

```
PUT http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes/1
Content-Type: application/json

{
    "id": 1,
    "nome": "João Silva Atualizado",
    "cpf": "123.456.789-00",
    "email": "joao.novo@email.com"
}
```

---

### Cenário 7: Testar Transações (Rollback)

**7.1. Criar Cliente com Endereço Inválido (deve fazer rollback)**

```
POST http://localhost:8080/ClienteEJB-1.0-SNAPSHOT/api/clientes
Content-Type: application/json

{
    "nome": "Teste Rollback",
    "cpf": "999.999.999-99",
    "email": "teste@email.com",
    "enderecos": [
        {
            "logradouro": "",
            "numero": "123",
            "cidade": "",
            "estado": "SP"
        }
    ]
}
```

**Resposta esperada**: 400 Bad Request - Nenhum dado deve ser salvo (rollback)

---

## 📊 Testes de Performance

### Criar Múltiplos Clientes

Use o Postman Runner para criar vários clientes:

1. Selecione a coleção
2. Clique em **Run**
3. Selecione "Criar Cliente"
4. Configure para executar 10-20 vezes
5. Observe o pool de EJBs funcionando

---

## 🔍 Verificar Respostas

### Resposta de Sucesso (200/201)

```json
{
    "id": 1,
    "nome": "João Silva",
    "cpf": "123.456.789-00",
    "email": "joao@email.com",
    "dataCadastro": "2025-11-03T23:07:45",
    "enderecos": [...],
    "telefones": [...]
}
```

### Resposta de Erro (400)

```json
{
    "message": "Violações de validação encontradas: \n- nome: Nome é obrigatório"
}
```

### Resposta de Erro (404)

```json
{
    "message": "Cliente com ID 999 não encontrado"
}
```

---

## ✅ Checklist de Testes

- [ ] Criar cliente completo (com endereços e telefones)
- [ ] Listar todos os clientes
- [ ] Buscar cliente por ID
- [ ] Buscar cliente por CPF
- [ ] Buscar clientes por nome
- [ ] Atualizar cliente
- [ ] Adicionar endereço
- [ ] Remover endereço
- [ ] Adicionar telefone
- [ ] Remover telefone
- [ ] Remover cliente
- [ ] Testar validações (campos obrigatórios)
- [ ] Testar CPF duplicado
- [ ] Testar rollback em caso de erro

---

## 🎯 Pronto para Testar!

Importe a coleção e execute os testes! 🚀

