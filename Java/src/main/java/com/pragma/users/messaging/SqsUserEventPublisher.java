package com.pragma.users.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.model.User;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class SqsUserEventPublisher implements UserEventPublisher {

    private final SqsClient sqsClient;
    private final String queueUrl;
    private final ObjectMapper objectMapper;

    public SqsUserEventPublisher(
            SqsClient sqsClient,
            String queueUrl
    ) {
        this.sqsClient = sqsClient;
        this.queueUrl = queueUrl;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void publish(User user) {

        try {
            String message = objectMapper.writeValueAsString(user);

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(message)
                    .build();

            sqsClient.sendMessage(request);

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Error serializing user event",
                    exception
            );
        }
    }
}