package com.manager.customer.clienteejb.mapper;

import com.manager.customer.clienteejb.dto.ClienteDTO;
import com.manager.customer.clienteejb.dto.EnderecoDTO;
import com.manager.customer.clienteejb.dto.TelefoneDTO;
import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;
import com.manager.customer.clienteejb.entity.TipoEndereco;
import com.manager.customer.clienteejb.entity.TipoTelefone;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteMapperTest {

    @Test
    void deveConverterClienteParaDTO() {
        // Arrange
        Cliente cliente = criarClienteCompleto();
        
        // Act
        ClienteDTO dto = ClienteMapper.toDTO(cliente);
        
        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getNome()).isEqualTo("João Silva");
        assertThat(dto.getCpf()).isEqualTo("123.456.789-00");
        assertThat(dto.getEmail()).isEqualTo("joao@email.com");
        assertThat(dto.getEnderecos()).hasSize(1);
        assertThat(dto.getTelefones()).hasSize(1);
    }

    @Test
    void deveRetornarNullQuandoClienteForNull() {
        // Act
        ClienteDTO dto = ClienteMapper.toDTO((Cliente) null);
        
        // Assert
        assertThat(dto).isNull();
    }

    @Test
    void deveConverterDTOParaCliente() {
        // Arrange
        ClienteDTO dto = criarClienteDTOCompleto();
        
        // Act
        Cliente cliente = ClienteMapper.toEntity(dto);
        
        // Assert
        assertThat(cliente).isNotNull();
        assertThat(cliente.getId()).isEqualTo(1L);
        assertThat(cliente.getNome()).isEqualTo("Maria Santos");
        assertThat(cliente.getCpf()).isEqualTo("987.654.321-00");
        assertThat(cliente.getEmail()).isEqualTo("maria@email.com");
        assertThat(cliente.getEnderecos()).hasSize(1);
        assertThat(cliente.getTelefones()).hasSize(1);
    }

    @Test
    void deveRetornarNullQuandoDTOForNull() {
        // Act
        Cliente cliente = ClienteMapper.toEntity((ClienteDTO) null);
        
        // Assert
        assertThat(cliente).isNull();
    }

    @Test
    void deveConverterEnderecoParaDTO() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setId(1L);
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setBairro("Centro");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setCep("01234-567");
        endereco.setTipoEndereco(TipoEndereco.RESIDENCIAL);
        
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        endereco.setCliente(cliente);
        
        // Act
        EnderecoDTO dto = ClienteMapper.toDTO(endereco);
        
        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getLogradouro()).isEqualTo("Rua das Flores");
        assertThat(dto.getClienteId()).isEqualTo(1L);
    }

    @Test
    void deveConverterDTOParaEndereco() {
        // Arrange
        EnderecoDTO dto = new EnderecoDTO();
        dto.setId(1L);
        dto.setLogradouro("Av. Paulista");
        dto.setNumero("1000");
        dto.setCidade("São Paulo");
        dto.setEstado("SP");
        dto.setTipoEndereco(TipoEndereco.COMERCIAL);
        
        // Act
        Endereco endereco = ClienteMapper.toEntity(dto);
        
        // Assert
        assertThat(endereco).isNotNull();
        assertThat(endereco.getId()).isEqualTo(1L);
        assertThat(endereco.getLogradouro()).isEqualTo("Av. Paulista");
    }

    @Test
    void deveConverterTelefoneParaDTO() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setId(1L);
        telefone.setDdd("11");
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);
        
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        telefone.setCliente(cliente);
        
        // Act
        TelefoneDTO dto = ClienteMapper.toDTO(telefone);
        
        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getDdd()).isEqualTo("11");
        assertThat(dto.getNumero()).isEqualTo("98765-4321");
        assertThat(dto.getClienteId()).isEqualTo(1L);
    }

    @Test
    void deveConverterDTOParaTelefone() {
        // Arrange
        TelefoneDTO dto = new TelefoneDTO();
        dto.setId(1L);
        dto.setDdd("21");
        dto.setNumero("99999-8888");
        dto.setTipoTelefone(TipoTelefone.COMERCIAL);
        
        // Act
        Telefone telefone = ClienteMapper.toEntity(dto);
        
        // Assert
        assertThat(telefone).isNotNull();
        assertThat(telefone.getId()).isEqualTo(1L);
        assertThat(telefone.getDdd()).isEqualTo("21");
        assertThat(telefone.getNumero()).isEqualTo("99999-8888");
    }

    @Test
    void deveConverterListaDeClientesParaDTOList() {
        // Arrange
        List<Cliente> clientes = new ArrayList<>();
        clientes.add(criarClienteCompleto());
        clientes.add(criarClienteCompleto());
        
        // Act
        List<ClienteDTO> dtos = ClienteMapper.toDTOList(clientes);
        
        // Assert
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getNome()).isEqualTo("João Silva");
    }

    @Test
    void deveRetornarListaVaziaQuandoListaForNull() {
        // Act
        List<ClienteDTO> dtos = ClienteMapper.toDTOList(null);
        
        // Assert
        assertThat(dtos).isEmpty();
    }

    @Test
    void deveManterRelacionamentosAoConverterParaDTO() {
        // Arrange
        Cliente cliente = criarClienteCompleto();
        
        // Act
        ClienteDTO dto = ClienteMapper.toDTO(cliente);
        
        // Assert
        assertThat(dto.getEnderecos()).isNotEmpty();
        assertThat(dto.getEnderecos().get(0).getLogradouro()).isEqualTo("Rua das Flores");
        assertThat(dto.getTelefones()).isNotEmpty();
        assertThat(dto.getTelefones().get(0).getNumero()).isEqualTo("98765-4321");
    }

    @Test
    void deveManterRelacionamentosAoConverterParaEntity() {
        // Arrange
        ClienteDTO dto = criarClienteDTOCompleto();
        
        // Act
        Cliente cliente = ClienteMapper.toEntity(dto);
        
        // Assert
        assertThat(cliente.getEnderecos()).isNotEmpty();
        assertThat(cliente.getEnderecos().get(0).getCliente()).isEqualTo(cliente);
        assertThat(cliente.getTelefones()).isNotEmpty();
        assertThat(cliente.getTelefones().get(0).getCliente()).isEqualTo(cliente);
    }

    // Helper methods
    private Cliente criarClienteCompleto() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");
        cliente.setDataNascimento(LocalDate.of(1990, 1, 1));
        cliente.setDataCadastro(LocalDateTime.now());
        
        Endereco endereco = new Endereco();
        endereco.setId(1L);
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setBairro("Centro");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setCep("01234-567");
        endereco.setTipoEndereco(TipoEndereco.RESIDENCIAL);
        cliente.addEndereco(endereco);
        
        Telefone telefone = new Telefone();
        telefone.setId(1L);
        telefone.setDdd("11");
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);
        cliente.addTelefone(telefone);
        
        return cliente;
    }

    private ClienteDTO criarClienteDTOCompleto() {
        ClienteDTO dto = new ClienteDTO();
        dto.setId(1L);
        dto.setNome("Maria Santos");
        dto.setCpf("987.654.321-00");
        dto.setEmail("maria@email.com");
        dto.setDataNascimento(LocalDate.of(1985, 5, 15));
        
        EnderecoDTO endereco = new EnderecoDTO();
        endereco.setId(1L);
        endereco.setLogradouro("Av. Paulista");
        endereco.setNumero("1000");
        endereco.setBairro("Bela Vista");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setCep("01310-100");
        endereco.setTipoEndereco(TipoEndereco.COMERCIAL);
        
        List<EnderecoDTO> enderecos = new ArrayList<>();
        enderecos.add(endereco);
        dto.setEnderecos(enderecos);
        
        TelefoneDTO telefone = new TelefoneDTO();
        telefone.setId(1L);
        telefone.setDdd("11");
        telefone.setNumero("99999-8888");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);
        
        List<TelefoneDTO> telefones = new ArrayList<>();
        telefones.add(telefone);
        dto.setTelefones(telefones);
        
        return dto;
    }
}

