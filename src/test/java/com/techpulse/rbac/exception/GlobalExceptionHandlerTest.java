package com.techpulse.rbac.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import com.techpulse.rbac.constant.AppMessages;
import com.techpulse.rbac.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        org.mockito.Mockito.when(request.getRequestURI())
                .thenReturn("/test/resource");
    }

    @Test
    void handlesResourceNotFound() {
        ResponseEntity<ApiError> response = handler.handleResourceNotFound(
                new ResourceNotFoundException("Missing resource"), request);

        assertResponse(response, NOT_FOUND, "Missing resource");
    }

    @Test
    void handlesDataIntegrityViolation() {
        ResponseEntity<ApiError> response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("duplicate"), request);

        assertResponse(response, CONFLICT, AppMessages.ROLE_ALREADY_EXISTS);
    }

    @Test
    void handlesUnreadableRequestBody() {
        ResponseEntity<ApiError> response = handler.handleUnreadableMessage(
                mock(HttpMessageNotReadableException.class), request);

        assertResponse(response, BAD_REQUEST, AppMessages.MALFORMED_JSON);
    }

    @Test
    void handlesTypeMismatch() {
        ResponseEntity<ApiError> response = handler.handleTypeMismatch(
                mock(MethodArgumentTypeMismatchException.class), request);

        assertResponse(response, BAD_REQUEST, AppMessages.INVALID_PARAMETER);
    }

    @Test
    void handlesAuthenticationFailure() {
        ResponseEntity<ApiError> response = handler.handleAuthentication(
                mock(AuthenticationException.class), request);

        assertResponse(
                response, UNAUTHORIZED, AppMessages.AUTHENTICATION_REQUIRED);
    }

    @Test
    void handlesUnexpectedFailureWithoutExposingExceptionMessage() {
        ResponseEntity<ApiError> response = handler.handleUnexpected(
                new Exception("internal detail"), request);

        assertResponse(
                response, INTERNAL_SERVER_ERROR,
                AppMessages.INTERNAL_SERVER_ERROR);
    }

    private void assertResponse(
            ResponseEntity<ApiError> response,
            org.springframework.http.HttpStatus expectedStatus,
            String expectedMessage) {
        assertEquals(expectedStatus, response.getStatusCode());
        assertEquals(expectedStatus.value(), response.getBody().getStatus());
        assertEquals(expectedMessage, response.getBody().getMessage());
        assertEquals("/test/resource", response.getBody().getPath());
    }
}
