package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.config.BeanConfiguration;
import com.pragma.users.model.User;
import com.pragma.users.service.UserService;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import com.pragma.users.messaging.UserEventPublisher;
import software.amazon.awssdk.core.exception.SdkException;

import java.util.Map;

public class CreateUserHandler implements
        RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserEventPublisher userEventPublisher;

    public CreateUserHandler() {
        this(
                BeanConfiguration.userService(),
                BeanConfiguration.userEventPublisher()
        );
    }

    public CreateUserHandler(
            UserService userService,
            UserEventPublisher userEventPublisher
    ) {
        this.userService = userService;
        this.userEventPublisher = userEventPublisher;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(
            APIGatewayV2HTTPEvent event,
            Context context
    ) {

        if (event == null || event.getBody() == null
                || event.getBody().isBlank()) {

            return buildResponse(
                    400,
                    "{\"message\":\"Body is required\"}"
            );
        }

        User user;

        try {
            user = objectMapper.readValue(event.getBody(), User.class);

        } catch (JsonProcessingException exception) {
            return buildResponse(
                    400,
                    "{\"message\":\"Invalid JSON\"}"
            );
        }

        if (!isValidUser(user)) {
            return buildResponse(
                    400,
                    "{\"message\":\"Invalid user data\"}"
            );
        }

        try {
            User createdUser = userService.createUser(user);

            try {
                userEventPublisher.publish(createdUser);
            } catch (SdkException | IllegalStateException exception) {

                return buildResponse(
                        500,
                        "{\"message\":\"User created but notification could not be queued\"}"
                );
            }

            return buildResponse(
                    201,
                    objectMapper.writeValueAsString(createdUser)
            );

        } catch (ConditionalCheckFailedException exception) {
            return buildResponse(
                    409,
                    "{\"message\":\"User already exists\"}"
            );

        } catch (JsonProcessingException exception) {
            return buildResponse(
                    500,
                    "{\"message\":\"Internal server error\"}"
            );
        }
    }

    private boolean isValidUser(User user) {

        return user != null
                && user.id() != null
                && !user.id().isBlank()
                && user.nombre() != null
                && !user.nombre().isBlank()
                && user.email() != null
                && user.email().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        );
    }

    private APIGatewayV2HTTPResponse buildResponse(
            int statusCode,
            String body
    ) {

        return APIGatewayV2HTTPResponse.builder()
                .withStatusCode(statusCode)
                .withHeaders(Map.of(
                        "Content-Type", "application/json"
                ))
                .withBody(body)
                .build();
    }
}