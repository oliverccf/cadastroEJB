package com.manager.customer.clienteejb.dto;

import com.manager.customer.clienteejb.entity.TipoTelefone;

public class TelefoneDTO {
    
    private Long id;
    private String numero;
    private String ddd;
    private TipoTelefone tipoTelefone;
    private Long clienteId;
    
    public TelefoneDTO() {
    }
    
    public TelefoneDTO(String numero, String ddd, TipoTelefone tipoTelefone) {
        this.numero = numero;
        this.ddd = ddd;
        this.tipoTelefone = tipoTelefone;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumero() {
        return numero;
    }
    
    public void setNumero(String numero) {
        this.numero = numero;
    }
    
    public String getDdd() {
        return ddd;
    }
    
    public void setDdd(String ddd) {
        this.ddd = ddd;
    }
    
    public TipoTelefone getTipoTelefone() {
        return tipoTelefone;
    }
    
    public void setTipoTelefone(TipoTelefone tipoTelefone) {
        this.tipoTelefone = tipoTelefone;
    }
    
    public Long getClienteId() {
        return clienteId;
    }
    
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }
}

