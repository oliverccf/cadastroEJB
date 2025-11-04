package com.manager.customer.clienteejb;

import com.manager.customer.clienteejb.dto.ClienteDTO;
import com.manager.customer.clienteejb.dto.EnderecoDTO;
import com.manager.customer.clienteejb.dto.TelefoneDTO;
import com.manager.customer.clienteejb.entity.Cliente;
import com.manager.customer.clienteejb.entity.Endereco;
import com.manager.customer.clienteejb.entity.Telefone;
import com.manager.customer.clienteejb.mapper.ClienteMapper;
import jakarta.ejb.EJB;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {
    
    @EJB
    private ClienteEjb clienteEjb;
    
    /**
     * Cria um novo cliente
     * POST /api/clientes
     */
    @POST
    public Response criarCliente(ClienteDTO clienteDTO) {
        try {
            Cliente cliente = ClienteMapper.toEntity(clienteDTO);
            Cliente clienteCriado = clienteEjb.criarCliente(cliente);
            ClienteDTO dto = ClienteMapper.toDTO(clienteCriado);
            
            return Response.created(URI.create("/api/clientes/" + dto.getId()))
                    .entity(dto)
                    .build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (ConstraintViolationException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Erro de validação: " + e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao criar cliente: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Busca um cliente por ID
     * GET /api/clientes/{id}
     */
    @GET
    @Path("/{id}")
    public Response buscarClientePorId(@PathParam("id") Long id) {
        try {
            Cliente cliente = clienteEjb.buscarClientePorId(id);
            if (cliente == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Cliente com ID " + id + " não encontrado"))
                        .build();
            }
            
            ClienteDTO dto = ClienteMapper.toDTO(cliente);
            return Response.ok(dto).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao buscar cliente: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Busca um cliente por CPF
     * GET /api/clientes/cpf/{cpf}
     */
    @GET
    @Path("/cpf/{cpf}")
    public Response buscarClientePorCpf(@PathParam("cpf") String cpf) {
        try {
            Cliente cliente = clienteEjb.buscarClientePorCpf(cpf);
            if (cliente == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Cliente com CPF " + cpf + " não encontrado"))
                        .build();
            }
            
            ClienteDTO dto = ClienteMapper.toDTO(cliente);
            return Response.ok(dto).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao buscar cliente: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Lista todos os clientes
     * GET /api/clientes
     */
    @GET
    public Response listarTodosClientes() {
        try {
            List<Cliente> clientes = clienteEjb.listarTodosClientes();
            List<ClienteDTO> dtos = ClienteMapper.toDTOList(clientes);
            return Response.ok(dtos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao listar clientes: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Busca clientes por nome (busca parcial)
     * GET /api/clientes?nome={nome}
     */
    @GET
    @Path("/buscar")
    public Response buscarClientesPorNome(@QueryParam("nome") String nome) {
        try {
            List<Cliente> clientes = clienteEjb.buscarClientesPorNome(nome);
            List<ClienteDTO> dtos = ClienteMapper.toDTOList(clientes);
            return Response.ok(dtos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao buscar clientes: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Atualiza um cliente existente
     * PUT /api/clientes/{id}
     */
    @PUT
    @Path("/{id}")
    public Response atualizarCliente(@PathParam("id") Long id, ClienteDTO clienteDTO) {
        try {
            // Valida se os IDs coincidem
            if (clienteDTO.getId() != null && !clienteDTO.getId().equals(id)) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErrorResponse("ID do path não coincide com ID do body"))
                        .build();
            }
            
            clienteDTO.setId(id);
            Cliente cliente = ClienteMapper.toEntity(clienteDTO);
            Cliente clienteAtualizado = clienteEjb.atualizarCliente(cliente);
            ClienteDTO dto = ClienteMapper.toDTO(clienteAtualizado);
            
            return Response.ok(dto).build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (ConstraintViolationException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Erro de validação: " + e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao atualizar cliente: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Remove um cliente
     * DELETE /api/clientes/{id}
     */
    @DELETE
    @Path("/{id}")
    public Response removerCliente(@PathParam("id") Long id) {
        try {
            clienteEjb.removerCliente(id);
            return Response.noContent().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (IllegalStateException e) {
            // Cliente não encontrado
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao remover cliente: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Adiciona um endereço a um cliente
     * POST /api/clientes/{clienteId}/enderecos
     */
    @POST
    @Path("/{clienteId}/enderecos")
    public Response adicionarEndereco(@PathParam("clienteId") Long clienteId, EnderecoDTO enderecoDTO) {
        try {
            Endereco endereco = ClienteMapper.toEntity(enderecoDTO);
            Endereco enderecoCriado = clienteEjb.adicionarEndereco(clienteId, endereco);
            EnderecoDTO dto = ClienteMapper.toDTO(enderecoCriado);
            
            return Response.created(URI.create("/api/clientes/" + clienteId + "/enderecos/" + dto.getId()))
                    .entity(dto)
                    .build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (ConstraintViolationException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Erro de validação: " + e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao adicionar endereço: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Remove um endereço de um cliente
     * DELETE /api/clientes/{clienteId}/enderecos/{enderecoId}
     */
    @DELETE
    @Path("/{clienteId}/enderecos/{enderecoId}")
    public Response removerEndereco(@PathParam("clienteId") Long clienteId, 
                                    @PathParam("enderecoId") Long enderecoId) {
        try {
            clienteEjb.removerEndereco(clienteId, enderecoId);
            return Response.noContent().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao remover endereço: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Adiciona um telefone a um cliente
     * POST /api/clientes/{clienteId}/telefones
     */
    @POST
    @Path("/{clienteId}/telefones")
    public Response adicionarTelefone(@PathParam("clienteId") Long clienteId, TelefoneDTO telefoneDTO) {
        try {
            Telefone telefone = ClienteMapper.toEntity(telefoneDTO);
            Telefone telefoneCriado = clienteEjb.adicionarTelefone(clienteId, telefone);
            TelefoneDTO dto = ClienteMapper.toDTO(telefoneCriado);
            
            return Response.created(URI.create("/api/clientes/" + clienteId + "/telefones/" + dto.getId()))
                    .entity(dto)
                    .build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (ConstraintViolationException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Erro de validação: " + e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao adicionar telefone: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Remove um telefone de um cliente
     * DELETE /api/clientes/{clienteId}/telefones/{telefoneId}
     */
    @DELETE
    @Path("/{clienteId}/telefones/{telefoneId}")
    public Response removerTelefone(@PathParam("clienteId") Long clienteId, 
                                   @PathParam("telefoneId") Long telefoneId) {
        try {
            clienteEjb.removerTelefone(clienteId, telefoneId);
            return Response.noContent().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erro ao remover telefone: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * Classe auxiliar para respostas de erro
     */
    public static class ErrorResponse {
        private String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}

