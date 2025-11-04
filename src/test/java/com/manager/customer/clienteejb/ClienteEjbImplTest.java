package com.manager.customer.clienteejb;

import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;
import com.manager.customer.clienteejb.entity.TipoEndereco;
import com.manager.customer.clienteejb.entity.TipoTelefone;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteEjbImplTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private TypedQuery<Cliente> clienteQuery;

    @InjectMocks
    private ClienteEjbImpl clienteEjb;

    private Cliente cliente;
    private Endereco endereco;
    private Telefone telefone;

    @BeforeEach
    void setUp() {
        cliente = criarClienteValido();
        endereco = criarEnderecoValido();
        telefone = criarTelefoneValido();
    }

    // ==================== Testes de Criação ====================

    @Test
    void deveCriarClienteComSucesso() {
        // Arrange
        when(entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class))
                .thenReturn(clienteQuery);
        when(clienteQuery.setParameter(anyString(), any())).thenReturn(clienteQuery);
        when(clienteQuery.getSingleResult()).thenThrow(new NoResultException());

        // Act
        Cliente resultado = clienteEjb.criarCliente(cliente);

        // Assert
        assertThat(resultado).isNotNull();
        verify(entityManager).persist(cliente);
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoQuandoClienteForNulo() {
        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.criarCliente(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não pode ser nulo");
    }

    @Test
    void deveLancarExcecaoQuandoCPFJaExiste() {
        // Arrange
        Cliente clienteExistente = new Cliente();
        clienteExistente.setId(2L);
        
        when(entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class))
                .thenReturn(clienteQuery);
        when(clienteQuery.setParameter(anyString(), any())).thenReturn(clienteQuery);
        when(clienteQuery.getSingleResult()).thenReturn(clienteExistente);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.criarCliente(cliente))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("já existe");
    }

    @Test
    void deveLancarExcecaoQuandoClienteInvalido() {
        // Arrange
        Cliente clienteInvalido = new Cliente();
        // Cliente sem nome e CPF (inválido)

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.criarCliente(clienteInvalido))
                .isInstanceOf(ConstraintViolationException.class);
    }

    // ==================== Testes de Busca ====================

    @Test
    void deveBuscarClientePorId() {
        // Arrange
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);

        // Act
        Cliente resultado = clienteEjb.buscarClientePorId(1L);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        verify(entityManager).find(Cliente.class, 1L);
    }

    @Test
    void deveRetornarNullQuandoIdForNull() {
        // Act
        Cliente resultado = clienteEjb.buscarClientePorId(null);

        // Assert
        assertThat(resultado).isNull();
        verify(entityManager, never()).find(any(), any());
    }

    @Test
    void deveRetornarNullQuandoClienteNaoExistir() {
        // Arrange
        when(entityManager.find(Cliente.class, 999L)).thenReturn(null);

        // Act
        Cliente resultado = clienteEjb.buscarClientePorId(999L);

        // Assert
        assertThat(resultado).isNull();
    }

    @Test
    void deveBuscarClientePorCPF() {
        // Arrange
        when(entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class))
                .thenReturn(clienteQuery);
        when(clienteQuery.setParameter(anyString(), any())).thenReturn(clienteQuery);
        when(clienteQuery.getSingleResult()).thenReturn(cliente);

        // Act
        Cliente resultado = clienteEjb.buscarClientePorCpf("123.456.789-00");

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCpf()).isEqualTo("123.456.789-00");
    }

    @Test
    void deveRetornarNullQuandoCPFNaoExistir() {
        // Arrange
        when(entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class))
                .thenReturn(clienteQuery);
        when(clienteQuery.setParameter(anyString(), any())).thenReturn(clienteQuery);
        when(clienteQuery.getSingleResult()).thenThrow(new NoResultException());

        // Act
        Cliente resultado = clienteEjb.buscarClientePorCpf("999.999.999-99");

        // Assert
        assertThat(resultado).isNull();
    }

    @Test
    void deveListarTodosOsClientes() {
        // Arrange
        List<Cliente> clientes = Arrays.asList(cliente, criarClienteValido());
        when(entityManager.createNamedQuery("Cliente.findAll", Cliente.class))
                .thenReturn(clienteQuery);
        when(clienteQuery.getResultList()).thenReturn(clientes);

        // Act
        List<Cliente> resultado = clienteEjb.listarTodosClientes();

        // Assert
        assertThat(resultado).hasSize(2);
    }

    @Test
    void deveBuscarClientesPorNome() {
        // Arrange
        when(entityManager.createQuery(anyString(), eq(Cliente.class)))
                .thenReturn(clienteQuery);
        when(clienteQuery.setParameter(anyString(), any())).thenReturn(clienteQuery);
        when(clienteQuery.getResultList()).thenReturn(Arrays.asList(cliente));

        // Act
        List<Cliente> resultado = clienteEjb.buscarClientesPorNome("João");

        // Assert
        assertThat(resultado).hasSize(1);
        verify(clienteQuery).setParameter("nome", "%João%");
    }

    // ==================== Testes de Atualização ====================

    @Test
    void deveAtualizarClienteComSucesso() {
        // Arrange
        Cliente clienteAtualizado = criarClienteValido();
        clienteAtualizado.setNome("Nome Atualizado");
        
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);
        when(entityManager.merge(any(Cliente.class))).thenReturn(clienteAtualizado);

        // Act
        Cliente resultado = clienteEjb.atualizarCliente(clienteAtualizado);

        // Assert
        assertThat(resultado).isNotNull();
        verify(entityManager).merge(any(Cliente.class));
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoAoAtualizarClienteInexistente() {
        // Arrange
        when(entityManager.find(Cliente.class, 1L)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.atualizarCliente(cliente))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    void deveLancarExcecaoAoAtualizarComCPFDuplicado() {
        // Arrange
        Cliente outroCliente = new Cliente();
        outroCliente.setId(2L);
        outroCliente.setCpf("987.654.321-00");
        
        Cliente clienteAtualizado = criarClienteValido();
        clienteAtualizado.setCpf("987.654.321-00");
        
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);
        when(entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class))
                .thenReturn(clienteQuery);
        when(clienteQuery.setParameter(anyString(), any())).thenReturn(clienteQuery);
        when(clienteQuery.getSingleResult()).thenReturn(outroCliente);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.atualizarCliente(clienteAtualizado))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("já está em uso");
    }

    // ==================== Testes de Remoção ====================

    @Test
    void deveRemoverClienteComSucesso() {
        // Arrange
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);

        // Act
        clienteEjb.removerCliente(1L);

        // Assert
        verify(entityManager).remove(cliente);
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoAoRemoverClienteInexistente() {
        // Arrange
        when(entityManager.find(Cliente.class, 999L)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.removerCliente(999L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    void deveLancarExcecaoAoRemoverComIdNulo() {
        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.removerCliente(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não pode ser nulo");
    }

    // ==================== Testes de Endereço ====================

    @Test
    void deveAdicionarEnderecoComSucesso() {
        // Arrange
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);

        // Act
        Endereco resultado = clienteEjb.adicionarEndereco(1L, endereco);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCliente()).isEqualTo(cliente);
        verify(entityManager).persist(endereco);
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoAoAdicionarEnderecoEmClienteInexistente() {
        // Arrange
        when(entityManager.find(Cliente.class, 999L)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.adicionarEndereco(999L, endereco))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    void deveRemoverEnderecoComSucesso() {
        // Arrange
        endereco.setCliente(cliente);
        endereco.setId(1L);
        cliente.addEndereco(endereco);
        
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);
        when(entityManager.find(Endereco.class, 1L)).thenReturn(endereco);

        // Act
        clienteEjb.removerEndereco(1L, 1L);

        // Assert
        verify(entityManager).remove(endereco);
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoAoRemoverEnderecoDeOutroCliente() {
        // Arrange
        Cliente outroCliente = new Cliente();
        outroCliente.setId(2L);
        endereco.setCliente(outroCliente);
        endereco.setId(1L);
        
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);
        when(entityManager.find(Endereco.class, 1L)).thenReturn(endereco);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.removerEndereco(1L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("não pertence");
    }

    // ==================== Testes de Telefone ====================

    @Test
    void deveAdicionarTelefoneComSucesso() {
        // Arrange
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);

        // Act
        Telefone resultado = clienteEjb.adicionarTelefone(1L, telefone);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCliente()).isEqualTo(cliente);
        verify(entityManager).persist(telefone);
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoAoAdicionarTelefoneEmClienteInexistente() {
        // Arrange
        when(entityManager.find(Cliente.class, 999L)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.adicionarTelefone(999L, telefone))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    void deveRemoverTelefoneComSucesso() {
        // Arrange
        telefone.setCliente(cliente);
        telefone.setId(1L);
        cliente.addTelefone(telefone);
        
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);
        when(entityManager.find(Telefone.class, 1L)).thenReturn(telefone);

        // Act
        clienteEjb.removerTelefone(1L, 1L);

        // Assert
        verify(entityManager).remove(telefone);
        verify(entityManager).flush();
    }

    @Test
    void deveLancarExcecaoAoRemoverTelefoneDeOutroCliente() {
        // Arrange
        Cliente outroCliente = new Cliente();
        outroCliente.setId(2L);
        telefone.setCliente(outroCliente);
        telefone.setId(1L);
        
        when(entityManager.find(Cliente.class, 1L)).thenReturn(cliente);
        when(entityManager.find(Telefone.class, 1L)).thenReturn(telefone);

        // Act & Assert
        assertThatThrownBy(() -> clienteEjb.removerTelefone(1L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("não pertence");
    }

    // ==================== Helper Methods ====================

    private Cliente criarClienteValido() {
        Cliente c = new Cliente();
        c.setId(1L);
        c.setNome("João Silva");
        c.setCpf("123.456.789-00");
        c.setEmail("joao@email.com");
        c.setDataNascimento(LocalDate.of(1990, 1, 1));
        return c;
    }

    private Endereco criarEnderecoValido() {
        Endereco e = new Endereco();
        e.setLogradouro("Rua das Flores");
        e.setNumero("123");
        e.setBairro("Centro");
        e.setCidade("São Paulo");
        e.setEstado("SP");
        e.setCep("01234-567");
        e.setTipoEndereco(TipoEndereco.RESIDENCIAL);
        return e;
    }

    private Telefone criarTelefoneValido() {
        Telefone t = new Telefone();
        t.setDdd("11");
        t.setNumero("98765-4321");
        t.setTipoTelefone(TipoTelefone.CELULAR);
        return t;
    }
}

