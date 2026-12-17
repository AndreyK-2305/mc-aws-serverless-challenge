package com.pragma.users.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SqsException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SqsUserEventPublisherTest {

    private static final String QUEUE_URL =
            "https://sqs.us-east-2.amazonaws.com/123456789012/users-queue-test";

    private SqsClient sqsClient;
    private SqsUserEventPublisher publisher;

    @BeforeEach
    void setUp() {

        sqsClient = mock(SqsClient.class);

        publisher = new SqsUserEventPublisher(
                sqsClient,
                QUEUE_URL
        );
    }

    @Test
    void shouldPublishUserInformation() throws Exception {

        // Arrange
        User user = new User(
                "4",
                "Kevin",
                "kevin@example.com"
        );

        // Act
        publisher.publish(user);

        // Assert
        ArgumentCaptor<SendMessageRequest> captor =
                ArgumentCaptor.forClass(SendMessageRequest.class);

        verify(sqsClient).sendMessage(captor.capture());

        SendMessageRequest request = captor.getValue();

        assertEquals(QUEUE_URL, request.queueUrl());

        var body = new ObjectMapper()
                .readTree(request.messageBody());

        assertEquals("4", body.get("id").asText());
        assertEquals("Kevin", body.get("nombre").asText());
        assertEquals("kevin@example.com", body.get("email").asText());

        verifyNoMoreInteractions(sqsClient);
    }

    @Test
    void shouldPropagateSqsException() {

        // Arrange
        User user = new User(
                "4",
                "Kevin",
                "kevin@example.com"
        );

        when(sqsClient.sendMessage(any(SendMessageRequest.class)))
                .thenThrow(SqsException.builder()
                        .message("SQS unavailable")
                        .build());

        // Act & Assert
        assertThrows(
                SqsException.class,
                () -> publisher.publish(user)
        );

        verify(sqsClient).sendMessage(
                any(SendMessageRequest.class)
        );
    }
}