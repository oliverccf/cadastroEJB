package com.manager.customer.clienteejb.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void deveValidarClienteComDadosValidos() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveFalharQuandoNomeForNulo() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("nome");
    }

    @Test
    void deveFalharQuandoNomeForVazio() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
    }

    @Test
    void deveFalharQuandoCPFForNulo() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("cpf");
    }

    @Test
    void deveFalharQuandoEmailForInvalido() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("email-invalido");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("email");
    }

    @Test
    void deveAceitarClienteSemDataNascimento() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");
        cliente.setDataNascimento(null);

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveAceitarDataNascimentoPassada() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");
        cliente.setDataNascimento(LocalDate.of(1990, 1, 1));

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveFalharQuandoDataNascimentoForFutura() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");
        cliente.setDataNascimento(LocalDate.now().plusDays(1));

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
    }

    @Test
    void deveAceitarNomeComAte100Caracteres() {
        // Arrange
        String nome = "A".repeat(100);
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveFalharQuandoNomeTerMaisDe100Caracteres() {
        // Arrange
        String nome = "A".repeat(101);
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setCpf("123.456.789-00");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
    }

    @Test
    void deveFalharQuandoCPFTerMaisDe14Caracteres() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00-extra");
        cliente.setEmail("joao@email.com");

        // Act
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);

        // Assert
        assertThat(violations).isNotEmpty();
    }
}

