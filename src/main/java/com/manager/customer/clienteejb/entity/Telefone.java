package com.manager.customer.clienteejb.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

@Entity
@Table(name = "telefones")
public class Telefone implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    
    @NotBlank(message = "Número de telefone é obrigatório")
    @Size(max = 15, message = "Número não pode ter mais de 15 caracteres")
    @Column(name = "numero", nullable = false, length = 20)
    private String numero;
    
    @NotNull(message = "DDD é obrigatório")
    @Size(max = 3, message = "DDD não pode ter mais de 3 caracteres")
    @Column(name = "ddd", length = 3)
    private String ddd;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_telefone", length = 20)
    private TipoTelefone tipoTelefone; // CELULAR, RESIDENCIAL, COMERCIAL
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    
    public Telefone() {
    }
    
    public Telefone(String numero, String ddd, TipoTelefone tipoTelefone) {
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
    
    public Cliente getCliente() {
        return cliente;
    }
    
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Telefone telefone = (Telefone) o;
        return id != null && id.equals(telefone.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "Telefone{" +
                "id=" + id +
                ", numero='" + numero + '\'' +
                ", ddd='" + ddd + '\'' +
                ", tipoTelefone='" + tipoTelefone + '\'' +
                '}';
    }
}

