package com.spring.smartLoadApp.exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Exception Classes Tests")
class ExceptionTest {

    @Nested
    @DisplayName("InvalidPayloadException Tests")
    class InvalidPayloadExceptionTest {

        @Test
        @DisplayName("should create InvalidPayloadException with message")
        void shouldCreateInvalidPayloadExceptionWithMessage() {
            String message = "Invalid payload: missing required field";
            InvalidPayloadException exception = new InvalidPayloadException(message);

            assertNotNull(exception);
            assertEquals(message, exception.getMessage());
        }

        @Test
        @DisplayName("should extend RuntimeException")
        void shouldExtendRuntimeException() {
            InvalidPayloadException exception = new InvalidPayloadException("Test");

            assertInstanceOf(RuntimeException.class, exception);
        }

        @Test
        @DisplayName("should throw and catch exception")
        void shouldThrowAndCatchException() {
            String message = "Test message";

            assertThrows(InvalidPayloadException.class, () -> {
                throw new InvalidPayloadException(message);
            }, message);
        }

        @Test
        @DisplayName("should have correct message when caught")
        void shouldHaveCorrectMessageWhenCaught() {
            String expectedMessage = "Invalid payload: test message";

            try {
                throw new InvalidPayloadException(expectedMessage);
            } catch (InvalidPayloadException e) {
                assertEquals(expectedMessage, e.getMessage());
            }
        }

        @Test
        @DisplayName("should preserve stack trace")
        void shouldPreserveStackTrace() {
            InvalidPayloadException exception = new InvalidPayloadException("Test");
            StackTraceElement[] stackTrace = exception.getStackTrace();

            assertNotNull(stackTrace);
            assertTrue(stackTrace.length > 0);
        }

        @Test
        @DisplayName("should handle null message")
        void shouldHandleNullMessage() {
            InvalidPayloadException exception = new InvalidPayloadException(null);

            assertNull(exception.getMessage());
        }

        @Test
        @DisplayName("should handle empty message")
        void shouldHandleEmptyMessage() {
            InvalidPayloadException exception = new InvalidPayloadException("");

            assertEquals("", exception.getMessage());
        }

        @Test
        @DisplayName("should work in exception chain")
        void shouldWorkInExceptionChain() {
            Throwable cause = new IllegalArgumentException("Root cause");
            InvalidPayloadException exception = new InvalidPayloadException("Wrapper: " + cause.getMessage());

            assertTrue(exception.getMessage().contains("Wrapper"));
        }

        @Test
        @DisplayName("should handle long messages")
        void shouldHandleLongMessages() {
            String longMessage = "A".repeat(1000);
            InvalidPayloadException exception = new InvalidPayloadException(longMessage);

            assertEquals(longMessage, exception.getMessage());
            assertEquals(1000, exception.getMessage().length());
        }
    }

    @Nested
    @DisplayName("OptimizationFailureException Tests")
    class OptimizationFailureExceptionTest {

        @Test
        @DisplayName("should create OptimizationFailureException with message")
        void shouldCreateOptimizationFailureExceptionWithMessage() {
            String message = "Optimization engine failed";
            OptimizationFailureException exception = new OptimizationFailureException(message);

            assertNotNull(exception);
            assertEquals(message, exception.getMessage());
        }

        @Test
        @DisplayName("should extend RuntimeException")
        void shouldExtendRuntimeException() {
            OptimizationFailureException exception = new OptimizationFailureException("Test");

            assertInstanceOf(RuntimeException.class, exception);
        }

        @Test
        @DisplayName("should throw and catch exception")
        void shouldThrowAndCatchException() {
            String message = "Engine failure";

            assertThrows(OptimizationFailureException.class, () -> {
                throw new OptimizationFailureException(message);
            }, message);
        }

        @Test
        @DisplayName("should have correct message when caught")
        void shouldHaveCorrectMessageWhenCaught() {
            String expectedMessage = "Engine failed to process constraints: invalid data";

            try {
                throw new OptimizationFailureException(expectedMessage);
            } catch (OptimizationFailureException e) {
                assertEquals(expectedMessage, e.getMessage());
            }
        }

        @Test
        @DisplayName("should preserve stack trace")
        void shouldPreserveStackTrace() {
            OptimizationFailureException exception = new OptimizationFailureException("Test");
            StackTraceElement[] stackTrace = exception.getStackTrace();

            assertNotNull(stackTrace);
            assertTrue(stackTrace.length > 0);
        }

        @Test
        @DisplayName("should handle null message")
        void shouldHandleNullMessage() {
            OptimizationFailureException exception = new OptimizationFailureException(null);

            assertNull(exception.getMessage());
        }

        @Test
        @DisplayName("should handle empty message")
        void shouldHandleEmptyMessage() {
            OptimizationFailureException exception = new OptimizationFailureException("");

            assertEquals("", exception.getMessage());
        }

        @Test
        @DisplayName("should work in exception chain")
        void shouldWorkInExceptionChain() {
            Throwable cause = new RuntimeException("Root cause");
            OptimizationFailureException exception = new OptimizationFailureException("Wrapper: " + cause.getMessage());

            assertTrue(exception.getMessage().contains("Wrapper"));
        }

        @Test
        @DisplayName("should handle long messages")
        void shouldHandleLongMessages() {
            String longMessage = "B".repeat(1000);
            OptimizationFailureException exception = new OptimizationFailureException(longMessage);

            assertEquals(longMessage, exception.getMessage());
            assertEquals(1000, exception.getMessage().length());
        }
    }

    @Nested
    @DisplayName("GlobalExceptionHandler - MethodArgumentNotValidException")
    class GlobalExceptionHandlerMethodArgumentNotValid {

        @Test
        @DisplayName("should handle MethodArgumentNotValidException")
        void shouldHandleMethodArgumentNotValidException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();

            FieldError fieldError = new FieldError("Object", "id", "ID is required");
            List<FieldError> fieldErrors = List.of(fieldError);

            // 1. Mock the BindingResult first
            org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
            when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

            // 2. Mock the Exception and tell it to return the mocked BindingResult
            MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
            when(exception.getBindingResult()).thenReturn(bindingResult);

            ResponseEntity<Map<String, String>> response = handler.handleValidation(exception);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().containsKey("id"));
            assertEquals("ID is required", response.getBody().get("id"));
        }

        @Test
        @DisplayName("should handle multiple field validation errors")
        void shouldHandleMultipleFieldValidationErrors() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();

            List<FieldError> fieldErrors = List.of(
                    new FieldError("Object", "id", "ID is required"),
                    new FieldError("Object", "name", "Name is required"),
                    new FieldError("Object", "email", "Email format is invalid")
            );

            org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
            when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

            MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
            when(exception.getBindingResult()).thenReturn(bindingResult);

            ResponseEntity<Map<String, String>> response = handler.handleValidation(exception);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(3, response.getBody().size());
            assertTrue(response.getBody().containsKey("id"));
            assertTrue(response.getBody().containsKey("name"));
            assertTrue(response.getBody().containsKey("email"));
        }

        @Test
        @DisplayName("should handle empty field errors")
        void shouldHandleEmptyFieldErrors() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();

            org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
            when(bindingResult.getFieldErrors()).thenReturn(List.of());

            MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
            when(exception.getBindingResult()).thenReturn(bindingResult);

            ResponseEntity<Map<String, String>> response = handler.handleValidation(exception);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().isEmpty());
        }

        @Test
        @DisplayName("should return BAD_REQUEST status")
        void shouldReturnBadRequestStatus() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();

            org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
            when(bindingResult.getFieldErrors()).thenReturn(List.of());

            MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
            when(exception.getBindingResult()).thenReturn(bindingResult);

            ResponseEntity<Map<String, String>> response = handler.handleValidation(exception);

            assertEquals(400, response.getStatusCode().value());
        }
    }

    @Nested
    @DisplayName("GlobalExceptionHandler - HttpMessageNotReadableException")
    class GlobalExceptionHandlerHttpMessageNotReadable {

        @Test
        @DisplayName("should handle HttpMessageNotReadableException")
        void shouldHandleHttpMessageNotReadableException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

            ResponseEntity<Map<String, String>> response = handler.handleParsing(exception);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().containsKey("error"));
            assertTrue(response.getBody().get("error").contains("JSON"));
        }

        @Test
        @DisplayName("should return BAD_REQUEST status")
        void shouldReturnBadRequestStatus() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

            ResponseEntity<Map<String, String>> response = handler.handleParsing(exception);

            assertEquals(400, response.getStatusCode().value());
        }

        @Test
        @DisplayName("should return error message about JSON")
        void shouldReturnErrorMessageAboutJSON() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

            ResponseEntity<Map<String, String>> response = handler.handleParsing(exception);

            assertNotNull(response.getBody());
            String errorMessage = response.getBody().get("error");
            assertTrue(errorMessage.toLowerCase().contains("json") || errorMessage.toLowerCase().contains("malformed"));
        }
    }

    @Nested
    @DisplayName("GlobalExceptionHandler - OptimizationFailureException")
    class GlobalExceptionHandlerOptimizationFailure {

        @Test
        @DisplayName("should handle OptimizationFailureException")
        void shouldHandleOptimizationFailureException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            OptimizationFailureException exception = new OptimizationFailureException("Engine calculation failed");

            ResponseEntity<Map<String, String>> response = handler.handleBusinessLogic(exception);

            assertEquals(422, response.getStatusCode().value());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().containsKey("error"));
            assertEquals("Engine calculation failed", response.getBody().get("error"));
        }

        @Test
        @DisplayName("should return UNPROCESSABLE_ENTITY status")
        void shouldReturnUnprocessableEntityStatus() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            OptimizationFailureException exception = new OptimizationFailureException("Test");

            ResponseEntity<Map<String, String>> response = handler.handleBusinessLogic(exception);

            assertEquals(422, response.getStatusCode().value());
        }

        @Test
        @DisplayName("should preserve exception message")
        void shouldPreserveExceptionMessage() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            String message = "Custom engine failure message";
            OptimizationFailureException exception = new OptimizationFailureException(message);

            ResponseEntity<Map<String, String>> response = handler.handleBusinessLogic(exception);

            assertNotNull(response.getBody());
            assertEquals(message, response.getBody().get("error"));
        }
    }

    @Nested
    @DisplayName("GlobalExceptionHandler - InvalidPayloadException")
    class GlobalExceptionHandlerInvalidPayload {

        @Test
        @DisplayName("should handle InvalidPayloadException")
        void shouldHandleInvalidPayloadException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            InvalidPayloadException exception = new InvalidPayloadException("Invalid payload: missing order date");

            ResponseEntity<Map<String, String>> response = handler.handleCustomValidation(exception);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().containsKey("error"));
            assertEquals("Invalid payload: missing order date", response.getBody().get("error"));
        }

        @Test
        @DisplayName("should return BAD_REQUEST status")
        void shouldReturnBadRequestStatus() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            InvalidPayloadException exception = new InvalidPayloadException("Test");

            ResponseEntity<Map<String, String>> response = handler.handleCustomValidation(exception);

            assertEquals(400, response.getStatusCode().value());
        }

        @Test
        @DisplayName("should preserve exception message")
        void shouldPreserveExceptionMessage() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            String message = "Custom validation error message";
            InvalidPayloadException exception = new InvalidPayloadException(message);

            ResponseEntity<Map<String, String>> response = handler.handleCustomValidation(exception);

            assertNotNull(response.getBody());
            assertEquals(message, response.getBody().get("error"));
        }
    }

    @Nested
    @DisplayName("GlobalExceptionHandler - Generic Exception")
    class GlobalExceptionHandlerGeneric {

        @Test
        @DisplayName("should handle generic Exception")
        void shouldHandleGenericException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            Exception exception = new Exception("Unexpected error");

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(exception);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().containsKey("error"));
            assertTrue(response.getBody().get("error").toLowerCase().contains("error"));
        }

        @Test
        @DisplayName("should return INTERNAL_SERVER_ERROR status")
        void shouldReturnInternalServerErrorStatus() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            Exception exception = new Exception("Test");

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(exception);

            assertEquals(500, response.getStatusCode().value());
        }

        @Test
        @DisplayName("should return generic error message for security")
        void shouldReturnGenericErrorMessageForSecurity() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            Exception exception = new Exception("Sensitive information");

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(exception);

            assertNotNull(response.getBody());
            String errorMessage = response.getBody().get("error");
            assertFalse(errorMessage.contains("Sensitive"));
            assertTrue(errorMessage.toLowerCase().contains("error"));
        }

        @Test
        @DisplayName("should handle NullPointerException")
        void shouldHandleNullPointerException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            NullPointerException exception = new NullPointerException("Null value encountered");

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(exception);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        }

        @Test
        @DisplayName("should handle RuntimeException")
        void shouldHandleRuntimeException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            RuntimeException exception = new RuntimeException("Runtime error");

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(exception);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        }

        @Test
        @DisplayName("should handle IllegalArgumentException")
        void shouldHandleIllegalArgumentException() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();
            IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(exception);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        }
    }

    @Nested
    @DisplayName("GlobalExceptionHandler Response Structure")
    class GlobalExceptionHandlerResponseStructure {

        @Test
        @DisplayName("should always return Map response")
        void shouldAlwaysReturnMapResponse() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();

            ResponseEntity<Map<String, String>> response = handler.handleGeneric(new Exception("Test"));

            assertNotNull(response.getBody());
            assertInstanceOf(Map.class, response.getBody());
        }

        @Test
        @DisplayName("should include error key in all responses")
        void shouldIncludeErrorKeyInAllResponses() {
            GlobalExceptionHandler handler = new GlobalExceptionHandler();

            ResponseEntity<Map<String, String>> response1 = handler.handleBusinessLogic(new OptimizationFailureException("Test"));
            ResponseEntity<Map<String, String>> response2 = handler.handleCustomValidation(new InvalidPayloadException("Test"));
            ResponseEntity<Map<String, String>> response3 = handler.handleGeneric(new Exception("Test"));

            assertNotNull(response1.getBody());
            assertNotNull(response2.getBody());
            assertNotNull(response3.getBody());
            assertTrue(response1.getBody().containsKey("error"));
            assertTrue(response2.getBody().containsKey("error"));
            assertTrue(response3.getBody().containsKey("error"));
        }
    }
}

