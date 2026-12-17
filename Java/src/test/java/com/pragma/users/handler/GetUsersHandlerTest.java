package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.model.User;
import com.pragma.users.repository.UserRepository;
import com.pragma.users.service.UserService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class GetUsersHandlerTest {

    @Test
    void shouldReturnUsersSuccessfully() throws Exception {

        // Arrange
        UserRepository repository = mock(UserRepository.class);

        when(repository.getUsers()).thenReturn(List.of(
                new User("1", "Juan Perez", "juan@example.com"),
                new User("2", "Maria Garcia", "maria@example.com"),
                new User("3", "Carlos Lopez", "carlos@example.com")
        ));

        UserService service = new UserService(repository);
        GetUsersHandler handler = new GetUsersHandler(service);

        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        JsonNode body = new ObjectMapper()
                .readTree(response.getBody());

        assertEquals(200, response.getStatusCode());
        assertEquals(3, body.size());
        assertEquals("1", body.get(0).get("id").asText());
        assertEquals("Juan Perez", body.get(0).get("nombre").asText());
        assertEquals("juan@example.com", body.get(0).get("email").asText());

        verify(repository).getUsers();
    }

    @Test
    void shouldReturnEmptyListWhenNoUsersExist() {

        // Arrange
        UserRepository repository = mock(UserRepository.class);

        when(repository.getUsers()).thenReturn(List.of());

        GetUsersHandler handler = new GetUsersHandler(
                new UserService(repository)
        );

        // Act
        var response = handler.handleRequest(
                new APIGatewayV2HTTPEvent(), null
        );

        // Assert
        assertEquals(200, response.getStatusCode());
        assertEquals("[]", response.getBody());

        verify(repository).getUsers();
    }
}