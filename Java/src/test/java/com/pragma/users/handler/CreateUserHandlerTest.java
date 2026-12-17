package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.messaging.UserEventPublisher;
import com.pragma.users.model.User;
import com.pragma.users.repository.UserRepository;
import com.pragma.users.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;
import software.amazon.awssdk.services.sqs.model.SqsException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CreateUserHandlerTest {

    private UserRepository repository;
    private CreateUserHandler handler;
    private UserEventPublisher publisher;

    @BeforeEach
    void setUp() {

        repository = mock(UserRepository.class);
        publisher = mock(UserEventPublisher.class);

        UserService service = new UserService(repository);

        handler = new CreateUserHandler(service, publisher);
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

        InOrder order = inOrder(repository, publisher);

        order.verify(repository).createUser(expectedUser);
        order.verify(publisher).publish(expectedUser);

        verifyNoMoreInteractions(repository, publisher);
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

        verifyNoInteractions(repository, publisher);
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

        verifyNoInteractions(repository, publisher);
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

        verifyNoInteractions(repository, publisher);
    }

    @Test
    void shouldRejectEmptyBody() {

        // Arrange
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        assertEquals(400, response.getStatusCode());

        verifyNoInteractions(repository, publisher);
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
        verifyNoInteractions(publisher);
    }

    @Test
    void shouldHandleSqsPublicationFailure() {

        // Arrange
        User user = new User(
                "4",
                "Kevin",
                "kevin@example.com"
        );

        when(repository.createUser(user))
                .thenReturn(user);

        doThrow(SqsException.builder()
                .message("SQS unavailable")
                .build())
                .when(publisher)
                .publish(user);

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
        assertEquals(500, response.getStatusCode());

        InOrder order = inOrder(repository, publisher);

        order.verify(repository).createUser(user);
        order.verify(publisher).publish(user);

        verifyNoMoreInteractions(repository, publisher);
    }

    @Test
    void shouldNotPublishWhenPersistenceFails() {

        // Arrange
        User user = new User(
                "4",
                "Kevin",
                "kevin@example.com"
        );

        when(repository.createUser(user))
                .thenThrow(DynamoDbException.builder()
                        .message("DynamoDB unavailable")
                        .build());

        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        event.setBody("""
                {
                    "id": "4",
                    "nombre": "Kevin",
                    "email": "kevin@example.com"
                }
                """);

        // Act & Assert
        assertThrows(
                DynamoDbException.class,
                () -> handler.handleRequest(event, null)
        );

        verify(repository).createUser(user);
        verifyNoInteractions(publisher);
    }
}