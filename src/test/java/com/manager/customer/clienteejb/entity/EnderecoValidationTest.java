package com.manager.customer.clienteejb.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EnderecoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void deveValidarEnderecoComDadosValidos() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setBairro("Centro");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setCep("01234-567");
        endereco.setTipoEndereco(TipoEndereco.RESIDENCIAL);

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveFalharQuandoLogradouroForNulo() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("logradouro");
    }

    @Test
    void deveFalharQuandoCidadeForNula() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setEstado("SP");

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("cidade");
    }

    @Test
    void deveFalharQuandoEstadoForNulo() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("estado");
    }

    @Test
    void deveAceitarComplementoNulo() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setComplemento(null);

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveAceitarBairroNulo() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setBairro(null);

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveAceitarCepNulo() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setCep(null);

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveFalharQuandoEstadoTerMaisDe2Caracteres() {
        // Arrange
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SPX");

        // Act
        Set<ConstraintViolation<Endereco>> violations = validator.validate(endereco);

        // Assert
        assertThat(violations).isNotEmpty();
    }

    @Test
    void deveAceitarTodosOsTiposDeEndereco() {
        // Test RESIDENCIAL
        Endereco enderecoResidencial = criarEnderecoBase();
        enderecoResidencial.setTipoEndereco(TipoEndereco.RESIDENCIAL);
        assertThat(validator.validate(enderecoResidencial)).isEmpty();

        // Test COMERCIAL
        Endereco enderecoComercial = criarEnderecoBase();
        enderecoComercial.setTipoEndereco(TipoEndereco.COMERCIAL);
        assertThat(validator.validate(enderecoComercial)).isEmpty();

        // Test COBRANCA
        Endereco enderecoCobranca = criarEnderecoBase();
        enderecoCobranca.setTipoEndereco(TipoEndereco.COBRANCA);
        assertThat(validator.validate(enderecoCobranca)).isEmpty();
    }

    private Endereco criarEnderecoBase() {
        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        return endereco;
    }
}

