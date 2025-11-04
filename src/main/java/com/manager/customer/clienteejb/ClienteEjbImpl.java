package com.manager.customer.clienteejb;

import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.List;
import java.util.Set;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ClienteEjbImpl implements ClienteEjb {
    
    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;
    
    private Validator getValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        return factory.getValidator();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Cliente criarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        
        // Validação
        validarEntidade(cliente);
        
        // Verifica se CPF já existe
        Cliente existente = buscarClientePorCpf(cliente.getCpf());
        if (existente != null) {
            throw new IllegalStateException("Cliente com CPF " + cliente.getCpf() + " já existe");
        }
        
        // Persiste o cliente e suas associações
        entityManager.persist(cliente);
        entityManager.flush();
        
        return cliente;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Cliente buscarClientePorId(Long id) {
        if (id == null) {
            return null;
        }
        
        Cliente cliente = entityManager.find(Cliente.class, id);
        
        // Força o carregamento dos endereços e telefones se necessário
        if (cliente != null) {
            cliente.getEnderecos().size();
            cliente.getTelefones().size();
        }
        
        return cliente;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Cliente buscarClientePorCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return null;
        }
        
        TypedQuery<Cliente> query = entityManager.createNamedQuery("Cliente.findByCpf", Cliente.class);
        query.setParameter("cpf", cpf);
        
        try {
            Cliente cliente = query.getSingleResult();
            if (cliente != null) {
                cliente.getEnderecos().size();
                cliente.getTelefones().size();
            }
            return cliente;
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Cliente> listarTodosClientes() {
        TypedQuery<Cliente> query = entityManager.createNamedQuery("Cliente.findAll", Cliente.class);
        return query.getResultList();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Cliente atualizarCliente(Cliente cliente) {
        if (cliente == null || cliente.getId() == null) {
            throw new IllegalArgumentException("Cliente ou ID não pode ser nulo");
        }
        
        // Validação
        validarEntidade(cliente);
        
        // Verifica se o cliente existe
        Cliente clienteExistente = entityManager.find(Cliente.class, cliente.getId());
        if (clienteExistente == null) {
            throw new IllegalStateException("Cliente com ID " + cliente.getId() + " não encontrado");
        }
        
        // Verifica se o CPF foi alterado e se já existe outro cliente com esse CPF
        if (!clienteExistente.getCpf().equals(cliente.getCpf())) {
            Cliente outroCliente = buscarClientePorCpf(cliente.getCpf());
            if (outroCliente != null && !outroCliente.getId().equals(cliente.getId())) {
                throw new IllegalStateException("CPF " + cliente.getCpf() + " já está em uso por outro cliente");
            }
        }
        
        // Atualiza os dados do cliente
        clienteExistente.setNome(cliente.getNome());
        clienteExistente.setCpf(cliente.getCpf());
        clienteExistente.setEmail(cliente.getEmail());
        clienteExistente.setDataNascimento(cliente.getDataNascimento());
        
        // Merge retorna o objeto atualizado
        Cliente clienteAtualizado = entityManager.merge(clienteExistente);
        entityManager.flush();
        
        return clienteAtualizado;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void removerCliente(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID do cliente não pode ser nulo");
        }
        
        Cliente cliente = entityManager.find(Cliente.class, id);
        if (cliente == null) {
            throw new IllegalStateException("Cliente com ID " + id + " não encontrado");
        }
        
        // Remove o cliente (endereços e telefones serão removidos por cascade)
        entityManager.remove(cliente);
        entityManager.flush();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Endereco adicionarEndereco(Long clienteId, Endereco endereco) {
        if (clienteId == null) {
            throw new IllegalArgumentException("ID do cliente não pode ser nulo");
        }
        if (endereco == null) {
            throw new IllegalArgumentException("Endereço não pode ser nulo");
        }
        
        Cliente cliente = entityManager.find(Cliente.class, clienteId);
        if (cliente == null) {
            throw new IllegalStateException("Cliente com ID " + clienteId + " não encontrado");
        }
        
        // Validação
        validarEntidade(endereco);
        
        // Associa o endereço ao cliente
        endereco.setCliente(cliente);
        cliente.addEndereco(endereco);
        
        // Persiste o endereço
        entityManager.persist(endereco);
        entityManager.flush();
        
        return endereco;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void removerEndereco(Long clienteId, Long enderecoId) {
        if (clienteId == null) {
            throw new IllegalArgumentException("ID do cliente não pode ser nulo");
        }
        if (enderecoId == null) {
            throw new IllegalArgumentException("ID do endereço não pode ser nulo");
        }
        
        Cliente cliente = entityManager.find(Cliente.class, clienteId);
        if (cliente == null) {
            throw new IllegalStateException("Cliente com ID " + clienteId + " não encontrado");
        }
        
        Endereco endereco = entityManager.find(Endereco.class, enderecoId);
        if (endereco == null) {
            throw new IllegalStateException("Endereço com ID " + enderecoId + " não encontrado");
        }
        
        // Verifica se o endereço pertence ao cliente
        if (!endereco.getCliente().getId().equals(clienteId)) {
            throw new IllegalStateException("Endereço não pertence ao cliente informado");
        }
        
        // Remove o endereço
        cliente.removeEndereco(endereco);
        entityManager.remove(endereco);
        entityManager.flush();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Telefone adicionarTelefone(Long clienteId, Telefone telefone) {
        if (clienteId == null) {
            throw new IllegalArgumentException("ID do cliente não pode ser nulo");
        }
        if (telefone == null) {
            throw new IllegalArgumentException("Telefone não pode ser nulo");
        }
        
        Cliente cliente = entityManager.find(Cliente.class, clienteId);
        if (cliente == null) {
            throw new IllegalStateException("Cliente com ID " + clienteId + " não encontrado");
        }
        
        // Validação
        validarEntidade(telefone);
        
        // Associa o telefone ao cliente
        telefone.setCliente(cliente);
        cliente.addTelefone(telefone);
        
        // Persiste o telefone
        entityManager.persist(telefone);
        entityManager.flush();
        
        return telefone;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void removerTelefone(Long clienteId, Long telefoneId) {
        if (clienteId == null) {
            throw new IllegalArgumentException("ID do cliente não pode ser nulo");
        }
        if (telefoneId == null) {
            throw new IllegalArgumentException("ID do telefone não pode ser nulo");
        }
        
        Cliente cliente = entityManager.find(Cliente.class, clienteId);
        if (cliente == null) {
            throw new IllegalStateException("Cliente com ID " + clienteId + " não encontrado");
        }
        
        Telefone telefone = entityManager.find(Telefone.class, telefoneId);
        if (telefone == null) {
            throw new IllegalStateException("Telefone com ID " + telefoneId + " não encontrado");
        }
        
        // Verifica se o telefone pertence ao cliente
        if (!telefone.getCliente().getId().equals(clienteId)) {
            throw new IllegalStateException("Telefone não pertence ao cliente informado");
        }
        
        // Remove o telefone
        cliente.removeTelefone(telefone);
        entityManager.remove(telefone);
        entityManager.flush();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Cliente> buscarClientesPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return listarTodosClientes();
        }
        
        TypedQuery<Cliente> query = entityManager.createQuery(
            "SELECT c FROM Cliente c WHERE UPPER(c.nome) LIKE UPPER(:nome)", 
            Cliente.class
        );
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }
    
    /**
     * Valida uma entidade usando Bean Validation
     */
    private <T> void validarEntidade(T entidade) {
        Set<ConstraintViolation<T>> violations = getValidator().validate(entidade);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder("Violações de validação encontradas: ");
            for (ConstraintViolation<T> violation : violations) {
                sb.append("\n- ").append(violation.getPropertyPath())
                  .append(": ").append(violation.getMessage());
            }
            throw new ConstraintViolationException(sb.toString(), violations);
        }
    }
}
