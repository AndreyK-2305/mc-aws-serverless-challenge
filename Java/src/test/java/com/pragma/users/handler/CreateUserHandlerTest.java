package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.model.User;
import com.pragma.users.repository.UserRepository;
import com.pragma.users.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CreateUserHandlerTest {

    private UserRepository repository;
    private CreateUserHandler handler;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);

        UserService service = new UserService(repository);

        handler = new CreateUserHandler(service);
    }

    @Test
    void shouldCreateUserSuccessfully() throws Exception {

        // Arrange
        User expectedUser = new User(
                "4",
                "Kevin",
                "kevin@example.com"
        );

        when(repository.createUser(expectedUser))
                .thenReturn(expectedUser);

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

        verify(repository).createUser(expectedUser);
    }

    @Test
    void shouldRejectUserWithMissingFields() {

        // Arrange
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

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectInvalidEmail() {

        // Arrange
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

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectInvalidJson() {

        // Arrange
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        event.setBody("{invalid-json}");

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectEmptyBody() {

        // Arrange
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectDuplicatedUser() {

        // Arrange
        User user = new User(
                "4",
                "Kevin",
                "kevin@example.com"
        );

        when(repository.createUser(user))
                .thenThrow(
                        ConditionalCheckFailedException.builder()
                                .message("User already exists")
                                .build()
                );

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
        assertEquals(409, response.getStatusCode());

        verify(repository).createUser(user);
    }
}