package com.manager.customer.clienteejb.mapper;

import com.manager.customer.clienteejb.dto.ClienteDTO;
import com.manager.customer.clienteejb.dto.EnderecoDTO;
import com.manager.customer.clienteejb.dto.TelefoneDTO;
import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClienteMapper {
    
    public static ClienteDTO toDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        
        ClienteDTO dto = new ClienteDTO();
        dto.setId(cliente.getId());
        dto.setNome(cliente.getNome());
        dto.setCpf(cliente.getCpf());
        dto.setEmail(cliente.getEmail());
        dto.setDataNascimento(cliente.getDataNascimento());
        dto.setDataCadastro(cliente.getDataCadastro());
        
        if (cliente.getEnderecos() != null) {
            dto.setEnderecos(cliente.getEnderecos().stream()
                    .map(ClienteMapper::toDTO)
                    .collect(Collectors.toList()));
        }
        
        if (cliente.getTelefones() != null) {
            dto.setTelefones(cliente.getTelefones().stream()
                    .map(ClienteMapper::toDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    public static Cliente toEntity(ClienteDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Cliente cliente = new Cliente();
        cliente.setId(dto.getId());
        cliente.setNome(dto.getNome());
        cliente.setCpf(dto.getCpf());
        cliente.setEmail(dto.getEmail());
        cliente.setDataNascimento(dto.getDataNascimento());
        
        if (dto.getEnderecos() != null) {
            for (EnderecoDTO enderecoDTO : dto.getEnderecos()) {
                Endereco endereco = toEntity(enderecoDTO);
                cliente.addEndereco(endereco);
            }
        }
        
        if (dto.getTelefones() != null) {
            for (TelefoneDTO telefoneDTO : dto.getTelefones()) {
                Telefone telefone = toEntity(telefoneDTO);
                cliente.addTelefone(telefone);
            }
        }
        
        return cliente;
    }
    
    public static EnderecoDTO toDTO(Endereco endereco) {
        if (endereco == null) {
            return null;
        }
        
        EnderecoDTO dto = new EnderecoDTO();
        dto.setId(endereco.getId());
        dto.setLogradouro(endereco.getLogradouro());
        dto.setNumero(endereco.getNumero());
        dto.setComplemento(endereco.getComplemento());
        dto.setBairro(endereco.getBairro());
        dto.setCidade(endereco.getCidade());
        dto.setEstado(endereco.getEstado());
        dto.setCep(endereco.getCep());
        dto.setTipoEndereco(endereco.getTipoEndereco());
        if (endereco.getCliente() != null) {
            dto.setClienteId(endereco.getCliente().getId());
        }
        
        return dto;
    }
    
    public static Endereco toEntity(EnderecoDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Endereco endereco = new Endereco();
        endereco.setId(dto.getId());
        endereco.setLogradouro(dto.getLogradouro());
        endereco.setNumero(dto.getNumero());
        endereco.setComplemento(dto.getComplemento());
        endereco.setBairro(dto.getBairro());
        endereco.setCidade(dto.getCidade());
        endereco.setEstado(dto.getEstado());
        endereco.setCep(dto.getCep());
        endereco.setTipoEndereco(dto.getTipoEndereco());
        
        return endereco;
    }
    
    public static TelefoneDTO toDTO(Telefone telefone) {
        if (telefone == null) {
            return null;
        }
        
        TelefoneDTO dto = new TelefoneDTO();
        dto.setId(telefone.getId());
        dto.setNumero(telefone.getNumero());
        dto.setDdd(telefone.getDdd());
        dto.setTipoTelefone(telefone.getTipoTelefone());
        if (telefone.getCliente() != null) {
            dto.setClienteId(telefone.getCliente().getId());
        }
        
        return dto;
    }
    
    public static Telefone toEntity(TelefoneDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Telefone telefone = new Telefone();
        telefone.setId(dto.getId());
        telefone.setNumero(dto.getNumero());
        telefone.setDdd(dto.getDdd());
        telefone.setTipoTelefone(dto.getTipoTelefone());
        
        return telefone;
    }
    
    public static List<ClienteDTO> toDTOList(List<Cliente> clientes) {
        if (clientes == null) {
            return new ArrayList<>();
        }
        return clientes.stream()
                .map(ClienteMapper::toDTO)
                .collect(Collectors.toList());
    }
}

