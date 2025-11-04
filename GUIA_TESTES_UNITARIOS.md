# Guia de Testes Unitários - ClienteEJB

## 📋 Visão Geral

Este projeto contém uma suite completa de testes unitários para validar todos os componentes principais da aplicação.

## 🧪 Tipos de Testes

### 1. Testes de Mapper (`ClienteMapperTest`)
- **Localização**: `src/test/java/com/manager/customer/clienteejb/mapper/ClienteMapperTest.java`
- **Cobertura**: 
  - Conversão de entidades para DTOs
  - Conversão de DTOs para entidades
  - Conversão de listas
  - Tratamento de valores nulos
  - Manutenção de relacionamentos

### 2. Testes de EJB (`ClienteEjbImplTest`)
- **Localização**: `src/test/java/com/manager/customer/clienteejb/ClienteEjbImplTest.java`
- **Cobertura**:
  - ✅ Criação de clientes
  - ✅ Busca por ID, CPF e nome
  - ✅ Listagem de clientes
  - ✅ Atualização de clientes
  - ✅ Remoção de clientes
  - ✅ Adição/remoção de endereços
  - ✅ Adição/remoção de telefones
  - ✅ Validações de negócio
  - ✅ Tratamento de erros

**Tecnologias**: JUnit 5, Mockito, AssertJ

### 3. Testes de Resource (`ClienteResourceTest`)
- **Localização**: `src/test/java/com/manager/customer/clienteejb/ClienteResourceTest.java`
- **Cobertura**:
  - ✅ Endpoints GET (listar, buscar por ID, CPF, nome)
  - ✅ Endpoints POST (criar cliente, adicionar endereço/telefone)
  - ✅ Endpoints PUT (atualizar cliente)
  - ✅ Endpoints DELETE (remover cliente, endereço, telefone)
  - ✅ Códigos de resposta HTTP corretos
  - ✅ Tratamento de erros

**Tecnologias**: JUnit 5, Mockito, AssertJ

### 4. Testes de Validação de Entidades

#### 4.1 `ClienteValidationTest`
- Validação de campos obrigatórios (nome, CPF)
- Validação de email
- Validação de data de nascimento
- Validação de tamanho de campos

#### 4.2 `EnderecoValidationTest`
- Validação de campos obrigatórios (logradouro, cidade, estado)
- Validação de campos opcionais
- Validação de tipos de endereço
- Validação de tamanho de campos

#### 4.3 `TelefoneValidationTest`
- Validação de campos obrigatórios (DDD, número)
- Validação de tipos de telefone
- Validação de formato de números
- Validação de tamanho de campos

**Tecnologias**: JUnit 5, Jakarta Bean Validation, AssertJ

## 🚀 Como Executar os Testes

### Executar Todos os Testes

```bash
mvn test
```

### Executar Testes Específicos

```bash
# Testes de Mapper
mvn test -Dtest=ClienteMapperTest

# Testes de EJB
mvn test -Dtest=ClienteEjbImplTest

# Testes de Resource
mvn test -Dtest=ClienteResourceTest

# Testes de Validação
mvn test -Dtest=ClienteValidationTest,EnderecoValidationTest,TelefoneValidationTest
```

### Executar com Relatório de Cobertura

```bash
# Executar testes e gerar relatório
mvn clean test

# Ver relatório no console
mvn surefire-report:report
```

### Executar em Modo Verbose

```bash
mvn test -X
```

## 📊 Cobertura de Testes

### Componentes Testados

| Componente | Arquivo de Teste | Cenários | Status |
|------------|------------------|----------|--------|
| ClienteMapper | ClienteMapperTest | 12 | ✅ |
| ClienteEjbImpl | ClienteEjbImplTest | 28 | ✅ |
| ClienteResource | ClienteResourceTest | 18 | ✅ |
| Cliente (Validações) | ClienteValidationTest | 11 | ✅ |
| Endereco (Validações) | EnderecoValidationTest | 9 | ✅ |
| Telefone (Validações) | TelefoneValidationTest | 11 | ✅ |
| **TOTAL** | **6 classes** | **89 testes** | ✅ |

## 🎯 Cenários de Teste por Componente

### ClienteEjbImplTest

**Criação:**
- ✅ Criar cliente com sucesso
- ✅ Erro ao criar cliente nulo
- ✅ Erro ao criar com CPF duplicado
- ✅ Erro ao criar cliente inválido

**Busca:**
- ✅ Buscar por ID
- ✅ Buscar por CPF
- ✅ Buscar por nome
- ✅ Listar todos
- ✅ Retornar null para buscas sem resultado

**Atualização:**
- ✅ Atualizar cliente com sucesso
- ✅ Erro ao atualizar cliente inexistente
- ✅ Erro ao atualizar com CPF duplicado

**Remoção:**
- ✅ Remover cliente com sucesso
- ✅ Erro ao remover cliente inexistente
- ✅ Erro ao remover com ID nulo

**Endereços:**
- ✅ Adicionar endereço com sucesso
- ✅ Remover endereço com sucesso
- ✅ Erro ao adicionar em cliente inexistente
- ✅ Erro ao remover endereço de outro cliente

**Telefones:**
- ✅ Adicionar telefone com sucesso
- ✅ Remover telefone com sucesso
- ✅ Erro ao adicionar em cliente inexistente
- ✅ Erro ao remover telefone de outro cliente

### ClienteResourceTest

**GET:**
- ✅ Listar todos os clientes (200)
- ✅ Buscar por ID (200)
- ✅ Buscar por CPF (200)
- ✅ Buscar por nome (200)
- ✅ Cliente não encontrado (404)

**POST:**
- ✅ Criar cliente (201)
- ✅ Adicionar endereço (201)
- ✅ Adicionar telefone (201)
- ✅ Dados inválidos (400)
- ✅ Erro interno (500)

**PUT:**
- ✅ Atualizar cliente (200)
- ✅ IDs não coincidem (400)

**DELETE:**
- ✅ Remover cliente (204)
- ✅ Remover endereço (204)
- ✅ Remover telefone (204)
- ✅ Cliente não encontrado (404)

## 🛠️ Tecnologias de Teste

### JUnit 5 (Jupiter)
```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <version>5.11.0</version>
</dependency>
```

**Anotações usadas:**
- `@Test` - Marca métodos de teste
- `@BeforeEach` - Executado antes de cada teste
- `@BeforeAll` - Executado uma vez antes de todos os testes
- `@ExtendWith` - Extensões do JUnit

### Mockito
```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.14.2</version>
</dependency>
```

**Anotações usadas:**
- `@Mock` - Cria mocks
- `@InjectMocks` - Injeta mocks na classe testada
- `@ExtendWith(MockitoExtension.class)` - Integração com JUnit 5

**Métodos comuns:**
- `when()...thenReturn()` - Define comportamento de mocks
- `verify()` - Verifica chamadas de métodos
- `doThrow()` - Simula exceções
- `any()`, `eq()`, `anyString()` - Matchers

### AssertJ
```xml
<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <version>3.26.3</version>
</dependency>
```

**Assertions usadas:**
- `assertThat().isNotNull()`
- `assertThat().isEqualTo()`
- `assertThat().hasSize()`
- `assertThat().isEmpty()`
- `assertThatThrownBy()...isInstanceOf()`

## 📝 Exemplos de Uso

### Exemplo 1: Teste com Mock

```java
@Test
void deveCriarClienteComSucesso() {
    // Arrange - Preparar
    when(entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class))
            .thenReturn(clienteQuery);
    when(clienteQuery.getSingleResult()).thenThrow(new NoResultException());

    // Act - Executar
    Cliente resultado = clienteEjb.criarCliente(cliente);

    // Assert - Verificar
    assertThat(resultado).isNotNull();
    verify(entityManager).persist(cliente);
}
```

### Exemplo 2: Teste de Validação

```java
@Test
void deveFalharQuandoNomeForNulo() {
    // Arrange
    Cliente cliente = new Cliente();
    cliente.setCpf("123.456.789-00");

    // Act
    Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

    // Assert
    assertThat(violations).isNotEmpty();
}
```

### Exemplo 3: Teste de REST Endpoint

```java
@Test
void deveBuscarClientePorId() {
    // Arrange
    when(clienteEjb.buscarClientePorId(1L)).thenReturn(cliente);

    // Act
    Response response = clienteResource.buscarClientePorId(1L);

    // Assert
    assertThat(response.getStatus()).isEqualTo(200);
}
```

## 🐛 Depuração de Testes

### Executar um único teste

```bash
mvn test -Dtest=ClienteEjbImplTest#deveCriarClienteComSucesso
```

### Ver stack traces completos

```bash
mvn test -DtrimStackTrace=false
```

### Executar em modo debug

```bash
mvn test -Dmaven.surefire.debug
```

## ✅ Boas Práticas Implementadas

1. **AAA Pattern** (Arrange-Act-Assert)
   - Preparação clara dos dados de teste
   - Execução isolada da ação
   - Verificação explícita dos resultados

2. **Testes Isolados**
   - Cada teste é independente
   - Uso de mocks para isolar dependências
   - Sem dependência de banco de dados

3. **Nomenclatura Clara**
   - Métodos começam com `deve`
   - Descrevem o comportamento esperado
   - Fácil de entender sem ler o código

4. **Cobertura Completa**
   - Testes de sucesso (happy path)
   - Testes de erro (sad path)
   - Testes de validação
   - Testes de edge cases

5. **Assertions Fluentes**
   - Uso de AssertJ para legibilidade
   - Mensagens de erro claras
   - Verificações específicas

## 🎓 Próximos Passos

1. **Testes de Integração**
   - Usar Arquillian para testes com container real
   - Testar com banco de dados H2 em memória

2. **Testes de Performance**
   - JMH (Java Microbenchmark Harness)
   - Testes de carga

3. **Relatórios de Cobertura**
   - Adicionar JaCoCo para cobertura de código
   - Integrar com CI/CD

4. **Testes End-to-End**
   - REST Assured para testes de API
   - Testes completos do fluxo

## 📚 Recursos Adicionais

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)

## ✨ Pronto para Testar!

Execute os testes e veja tudo funcionando:

```bash
mvn clean test
```

Todos os 89 testes devem passar com sucesso! 🎉

