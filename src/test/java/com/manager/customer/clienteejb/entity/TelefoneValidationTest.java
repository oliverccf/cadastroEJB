package com.manager.customer.clienteejb.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TelefoneValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void deveValidarTelefoneComDadosValidos() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveFalharQuandoNumeroForNulo() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("numero");
    }

    @Test
    void deveFalharQuandoDDDForNulo() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .contains("ddd");
    }

    @Test
    void deveAceitarTipoTelefoneNulo() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(null);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveAceitarTodosOsTiposDeTelefone() {
        // Test CELULAR
        Telefone celular = criarTelefoneBase();
        celular.setTipoTelefone(TipoTelefone.CELULAR);
        assertThat(validator.validate(celular)).isEmpty();

        // Test RESIDENCIAL
        Telefone residencial = criarTelefoneBase();
        residencial.setTipoTelefone(TipoTelefone.RESIDENCIAL);
        assertThat(validator.validate(residencial)).isEmpty();

        // Test COMERCIAL
        Telefone comercial = criarTelefoneBase();
        comercial.setTipoTelefone(TipoTelefone.COMERCIAL);
        assertThat(validator.validate(comercial)).isEmpty();
    }

    @Test
    void deveFalharQuandoDDDTerMaisDe3Caracteres() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("1111");
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isNotEmpty();
    }

    @Test
    void deveFalharQuandoNumeroTerMaisDe15Caracteres() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setNumero("98765-4321-extra");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isNotEmpty();
    }

    @Test
    void deveAceitarNumerosSemFormatacao() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setNumero("987654321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void deveAceitarNumerosComFormatacao() {
        // Arrange
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setNumero("98765-4321");
        telefone.setTipoTelefone(TipoTelefone.CELULAR);

        // Act
        Set<ConstraintViolation<Telefone>> violations = validator.validate(telefone);

        // Assert
        assertThat(violations).isEmpty();
    }

    private Telefone criarTelefoneBase() {
        Telefone telefone = new Telefone();
        telefone.setDdd("11");
        telefone.setNumero("98765-4321");
        return telefone;
    }
}

