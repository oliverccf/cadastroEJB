package com.manager.customer.clienteejb;

import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;
import jakarta.ejb.Local;
import java.util.List;

@Local
public interface ClienteEjb {
    
    /**
     * Cria um novo cliente com endereços e telefones
     * @param cliente Cliente a ser criado
     * @return Cliente criado com ID gerado
     */
    Cliente criarCliente(Cliente cliente);
    
    /**
     * Busca um cliente por ID
     * @param id ID do cliente
     * @return Cliente encontrado ou null
     */
    Cliente buscarClientePorId(Long id);
    
    /**
     * Busca um cliente por CPF
     * @param cpf CPF do cliente
     * @return Cliente encontrado ou null
     */
    Cliente buscarClientePorCpf(String cpf);
    
    /**
     * Lista todos os clientes
     * @return Lista de clientes
     */
    List<Cliente> listarTodosClientes();
    
    /**
     * Atualiza um cliente existente
     * @param cliente Cliente com dados atualizados
     * @return Cliente atualizado
     */
    Cliente atualizarCliente(Cliente cliente);
    
    /**
     * Remove um cliente por ID
     * @param id ID do cliente a ser removido
     */
    void removerCliente(Long id);
    
    /**
     * Adiciona um endereço a um cliente existente
     * @param clienteId ID do cliente
     * @param endereco Endereço a ser adicionado
     * @return Endereço adicionado
     */
    Endereco adicionarEndereco(Long clienteId, Endereco endereco);
    
    /**
     * Remove um endereço de um cliente
     * @param clienteId ID do cliente
     * @param enderecoId ID do endereço a ser removido
     */
    void removerEndereco(Long clienteId, Long enderecoId);
    
    /**
     * Adiciona um telefone a um cliente existente
     * @param clienteId ID do cliente
     * @param telefone Telefone a ser adicionado
     * @return Telefone adicionado
     */
    Telefone adicionarTelefone(Long clienteId, Telefone telefone);
    
    /**
     * Remove um telefone de um cliente
     * @param clienteId ID do cliente
     * @param telefoneId ID do telefone a ser removido
     */
    void removerTelefone(Long clienteId, Long telefoneId);
    
    /**
     * Busca clientes por nome (busca parcial)
     * @param nome Nome ou parte do nome
     * @return Lista de clientes encontrados
     */
    List<Cliente> buscarClientesPorNome(String nome);
}
