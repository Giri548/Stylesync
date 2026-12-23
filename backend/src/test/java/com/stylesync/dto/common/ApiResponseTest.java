package com.stylesync.dto.common;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiResponseTest {

    @Test
    void okWithDataSetsDefaultMessageAndTimestamp() {
        ApiResponse<String> response = ApiResponse.ok("payload");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("payload", response.getData());
        assertNull(response.getErrors());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void okWithMessageAndDataPreservesBoth() {
        ApiResponse<Integer> response = ApiResponse.ok("Created", 42);

        assertTrue(response.isSuccess());
        assertEquals("Created", response.getMessage());
        assertEquals(42, response.getData());
        assertNull(response.getErrors());
    }

    @Test
    void errorSetsFailureFlagAndMessage() {
        ApiResponse<Void> response = ApiResponse.error("Not found");

        assertFalse(response.isSuccess());
        assertEquals("Not found", response.getMessage());
        assertNull(response.getData());
        assertNull(response.getErrors());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void validationErrorIncludesFieldErrorsMap() {
        Map<String, String> fieldErrors = Map.of("email", "must be a valid email");
        ApiResponse<Void> response = ApiResponse.validationError("Validation failed", fieldErrors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(fieldErrors, response.getErrors());
        assertNull(response.getData());
    }
}
