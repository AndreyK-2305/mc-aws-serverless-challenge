package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateUserHandlerTest {

    @Test
    void shouldCreateUserSuccessfully() throws Exception {
        // Arrange
        CreateUserHandler handler = new CreateUserHandler();
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        event.setBody("""
                {
                    "id": "4",
                    "nombre": "Kevin",
                    "email": "kevin@example.com"
                }
                """);

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        JsonNode body = new ObjectMapper()
                .readTree(response.getBody());

        assertEquals(201, response.getStatusCode());
        assertEquals("4", body.get("id").asText());
        assertEquals("Kevin", body.get("nombre").asText());
        assertEquals("kevin@example.com", body.get("email").asText());
    }

    @Test
    void shouldRejectUserWithMissingFields() {
        // Arrange
        CreateUserHandler handler = new CreateUserHandler();
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        event.setBody("""
                {
                    "id": "4",
                    "nombre": "Kevin"
                }
                """);

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());
    }

    @Test
    void shouldRejectInvalidEmail() {
        // Arrange
        CreateUserHandler handler = new CreateUserHandler();
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        event.setBody("""
                {
                    "id": "4",
                    "nombre": "Kevin",
                    "email": "invalid-email"
                }
                """);

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());
    }

    @Test
    void shouldRejectInvalidJson() {
        // Arrange
        CreateUserHandler handler = new CreateUserHandler();
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        event.setBody("{invalid-json}");

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());
    }

    @Test
    void shouldRejectEmptyBody() {
        // Arrange
        CreateUserHandler handler = new CreateUserHandler();
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());
    }
}