package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaris de BindingErrorsResponse (sense Spring).
 * Comproven el JSON complet: objectName, fieldName, fieldValue i errorMessage.
 */
class BindingErrorsResponseTests {

    @Test
    void noIdsProducesNoErrors() {
        BindingErrorsResponse response = new BindingErrorsResponse();
        assertThat(response.toJSON()).isEqualTo("[]");
    }

    @Test
    void onlyBodyIdAddsErrorWithAllFields() {
        BindingErrorsResponse response = new BindingErrorsResponse(null, 5);
        String json = response.toJSON();
        assertThat(json)
            .contains("\"objectName\":\"body\"")
            .contains("\"fieldName\":\"id\"")
            .contains("\"fieldValue\":\"5\"")
            .contains("\"errorMessage\":\"must not be specified\"");
    }

    @Test
    void singleIdConstructorBehavesAsOnlyBodyId() {
        BindingErrorsResponse response = new BindingErrorsResponse(7);
        assertThat(response.toJSON())
            .contains("\"fieldValue\":\"7\"")
            .contains("must not be specified");
    }

    @Test
    void differentPathAndBodyIdAddsMismatchError() {
        BindingErrorsResponse response = new BindingErrorsResponse(1, 2);
        assertThat(response.toJSON())
            .contains("\"objectName\":\"body\"")
            .contains("\"fieldName\":\"id\"")
            .contains("\"fieldValue\":\"2\"")
            .contains("does not match pathId: 1");
    }

    @Test
    void samePathAndBodyIdProducesNoErrors() {
        BindingErrorsResponse response = new BindingErrorsResponse(3, 3);
        assertThat(response.toJSON()).isEqualTo("[]");
    }

    @Test
    void onlyPathIdProducesNoErrors() {
        BindingErrorsResponse response = new BindingErrorsResponse(3, null);
        assertThat(response.toJSON()).isEqualTo("[]");
    }

    @Test
    void addAllErrorsCopiesAllFieldErrorData() {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "owner");
        result.addError(new FieldError("owner", "lastName", "buit", false, null, null, "no pot estar buit"));
        BindingErrorsResponse response = new BindingErrorsResponse();
        response.addAllErrors(result);
        assertThat(response.toJSON())
            .contains("\"objectName\":\"owner\"")
            .contains("\"fieldName\":\"lastName\"")
            .contains("\"fieldValue\":\"buit\"")
            .contains("\"errorMessage\":\"no pot estar buit\"");
        assertThat(response.toString()).startsWith("BindingErrorsResponse [bindingErrors=");
    }
}
