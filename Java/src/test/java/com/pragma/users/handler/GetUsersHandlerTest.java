package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GetUsersHandlerTest {

    @Test
    void shouldReturnUsersSuccessfully() throws Exception {
        // Arrange
        GetUsersHandler handler = new GetUsersHandler();
        APIGatewayV2HTTPEvent event = new APIGatewayV2HTTPEvent();

        // Act
        var response = handler.handleRequest(event, null);

        // Assert
        JsonNode body = new ObjectMapper().readTree(response.getBody());

        assertEquals(200, response.getStatusCode());
        assertEquals(3, body.size());
        assertEquals("1", body.get(0).get("id").asText());
        assertEquals("Juan Perez", body.get(0).get("nombre").asText());
        assertEquals("juan@example.com", body.get(0).get("email").asText());
    }
}