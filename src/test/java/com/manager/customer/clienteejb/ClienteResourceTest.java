package com.manager.customer.clienteejb;

import com.manager.customer.clienteejb.dto.ClienteDTO;
import com.manager.customer.clienteejb.dto.EnderecoDTO;
import com.manager.customer.clienteejb.dto.TelefoneDTO;
import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;
import com.manager.customer.clienteejb.entity.TipoEndereco;
import com.manager.customer.clienteejb.entity.TipoTelefone;
import jakarta.ws.rs.core.Response;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteResourceTest {

    @Mock
    private ClienteEjb clienteEjb;

    @InjectMocks
    private ClienteResource clienteResource;

    private Cliente cliente;
    private ClienteDTO clienteDTO;

    @BeforeEach
    void setUp() {
        cliente = criarClienteValido();
        clienteDTO = criarClienteDTOValido();
    }

    // ==================== Testes GET ====================

    @Test
    void deveListarTodosOsClientes() {
        // Arrange
        List<Cliente> clientes = Arrays.asList(cliente);
        when(clienteEjb.listarTodosClientes()).thenReturn(clientes);

        // Act
        Response response = clienteResource.listarTodosClientes();

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        @SuppressWarnings("unchecked")
        List<ClienteDTO> resultado = (List<ClienteDTO>) response.getEntity();
        assertThat(resultado).hasSize(1);
        verify(clienteEjb).listarTodosClientes();
    }

    @Test
    void deveBuscarClientePorId() {
        // Arrange
        when(clienteEjb.buscarClientePorId(1L)).thenReturn(cliente);

        // Act
        Response response = clienteResource.buscarClientePorId(1L);

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        ClienteDTO resultado = (ClienteDTO) response.getEntity();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNome()).isEqualTo("João Silva");
    }

    @Test
    void deveRetornar404QuandoClienteNaoExistir() {
        // Arrange
        when(clienteEjb.buscarClientePorId(999L)).thenReturn(null);

        // Act
        Response response = clienteResource.buscarClientePorId(999L);

        // Assert
        assertThat(response.getStatus()).isEqualTo(404);
    }

    @Test
    void deveBuscarClientePorCPF() {
        // Arrange
        when(clienteEjb.buscarClientePorCpf("123.456.789-00")).thenReturn(cliente);

        // Act
        Response response = clienteResource.buscarClientePorCpf("123.456.789-00");

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        ClienteDTO resultado = (ClienteDTO) response.getEntity();
        assertThat(resultado.getCpf()).isEqualTo("123.456.789-00");
    }

    @Test
    void deveBuscarClientesPorNome() {
        // Arrange
        List<Cliente> clientes = Arrays.asList(cliente);
        when(clienteEjb.buscarClientesPorNome("João")).thenReturn(clientes);

        // Act
        Response response = clienteResource.buscarClientesPorNome("João");

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        @SuppressWarnings("unchecked")
        List<ClienteDTO> resultado = (List<ClienteDTO>) response.getEntity();
        assertThat(resultado).hasSize(1);
    }

    // ==================== Testes POST ====================

    @Test
    void deveCriarClienteComSucesso() {
        // Arrange
        when(clienteEjb.criarCliente(any(Cliente.class))).thenReturn(cliente);

        // Act
        Response response = clienteResource.criarCliente(clienteDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(201);
        ClienteDTO resultado = (ClienteDTO) response.getEntity();
        assertThat(resultado.getNome()).isEqualTo("João Silva");
        verify(clienteEjb).criarCliente(any(Cliente.class));
    }

    @Test
    void deveRetornar400QuandoCriarClienteInvalido() {
        // Arrange
        when(clienteEjb.criarCliente(any(Cliente.class)))
                .thenThrow(new IllegalArgumentException("Cliente inválido"));

        // Act
        Response response = clienteResource.criarCliente(clienteDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(400);
    }

    @Test
    void deveRetornar500EmCasoDeErroInterno() {
        // Arrange
        when(clienteEjb.criarCliente(any(Cliente.class)))
                .thenThrow(new RuntimeException("Erro inesperado"));

        // Act
        Response response = clienteResource.criarCliente(clienteDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(500);
    }

    @Test
    void deveAdicionarEnderecoComSucesso() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setId(1L);
        when(clienteEjb.adicionarEndereco(eq(1L), any(Endereco.class))).thenReturn(endereco);

        EnderecoDTO enderecoDTO = new EnderecoDTO();
        enderecoDTO.setLogradouro("Rua das Flores");

        // Act
        Response response = clienteResource.adicionarEndereco(1L, enderecoDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(201);
        verify(clienteEjb).adicionarEndereco(eq(1L), any(Endereco.class));
    }

    @Test
    void deveAdicionarTelefoneComSucesso() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setId(1L);
        when(clienteEjb.adicionarTelefone(eq(1L), any(Telefone.class))).thenReturn(telefone);

        TelefoneDTO telefoneDTO = new TelefoneDTO();
        telefoneDTO.setNumero("98765-4321");

        // Act
        Response response = clienteResource.adicionarTelefone(1L, telefoneDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(201);
        verify(clienteEjb).adicionarTelefone(eq(1L), any(Telefone.class));
    }

    // ==================== Testes PUT ====================

    @Test
    void deveAtualizarClienteComSucesso() {
        // Arrange
        when(clienteEjb.atualizarCliente(any(Cliente.class))).thenReturn(cliente);

        // Act
        Response response = clienteResource.atualizarCliente(1L, clienteDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        verify(clienteEjb).atualizarCliente(any(Cliente.class));
    }

    @Test
    void deveRetornar400QuandoIDsNaoCoincidirem() {
        // Arrange
        clienteDTO.setId(2L);

        // Act
        Response response = clienteResource.atualizarCliente(1L, clienteDTO);

        // Assert
        assertThat(response.getStatus()).isEqualTo(400);
        verify(clienteEjb, never()).atualizarCliente(any());
    }

    // ==================== Testes DELETE ====================

    @Test
    void deveRemoverClienteComSucesso() {
        // Arrange
        doNothing().when(clienteEjb).removerCliente(1L);

        // Act
        Response response = clienteResource.removerCliente(1L);

        // Assert
        assertThat(response.getStatus()).isEqualTo(204);
        verify(clienteEjb).removerCliente(1L);
    }

    @Test
    void deveRetornar404AoRemoverClienteInexistente() {
        // Arrange
        doThrow(new IllegalStateException("Cliente não encontrado"))
                .when(clienteEjb).removerCliente(999L);

        // Act
        Response response = clienteResource.removerCliente(999L);

        // Assert
        assertThat(response.getStatus()).isEqualTo(404);
    }

    @Test
    void deveRemoverEnderecoComSucesso() {
        // Arrange
        doNothing().when(clienteEjb).removerEndereco(1L, 1L);

        // Act
        Response response = clienteResource.removerEndereco(1L, 1L);

        // Assert
        assertThat(response.getStatus()).isEqualTo(204);
        verify(clienteEjb).removerEndereco(1L, 1L);
    }

    @Test
    void deveRemoverTelefoneComSucesso() {
        // Arrange
        doNothing().when(clienteEjb).removerTelefone(1L, 1L);

        // Act
        Response response = clienteResource.removerTelefone(1L, 1L);

        // Assert
        assertThat(response.getStatus()).isEqualTo(204);
        verify(clienteEjb).removerTelefone(1L, 1L);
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

    private ClienteDTO criarClienteDTOValido() {
        ClienteDTO dto = new ClienteDTO();
        dto.setId(1L);
        dto.setNome("João Silva");
        dto.setCpf("123.456.789-00");
        dto.setEmail("joao@email.com");
        dto.setDataNascimento(LocalDate.of(1990, 1, 1));
        return dto;
    }
}

