package com.fszuberski.lockers.controller.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CreateRequestTest {
    private static ValidatorFactory validatorFactory;

    @BeforeAll
    static void openValidatorFactory() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void shouldRejectNameGivenItIsMissingOrBlank(String name) {
        // given: the name is absent, empty, or only whitespace
        var request = new CreateRequest(name, "north", "4");

        // when: validating the request
        var violations = validatorFactory.getValidator().validate(request);

        // then: the sole violation is the nonblank constraint on the name
        assertThat(violations).singleElement().satisfies(violation -> {
            assertThat(violation.getPropertyPath()).hasToString("name");
            assertThat(violation.getConstraintDescriptor().getAnnotation().annotationType())
                    .isEqualTo(NotBlank.class);
        });
    }

    @Test
    void shouldAcceptNameGivenItContainsText() {
        // given: the name contains text and an internal space
        var request = new CreateRequest("Ada Lovelace", "north", "4");

        // when: validating the request
        var violations = validatorFactory.getValidator().validate(request);

        // then: the request has no constraint violations
        assertThat(violations).isEmpty();
    }
}
