package com.pragma.users.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.config.BeanConfiguration;
import com.pragma.users.service.UserService;

import java.util.Map;

public class GetUsersHandler implements
        RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GetUsersHandler() {
        this(BeanConfiguration.userService());
    }

    public GetUsersHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(
            APIGatewayV2HTTPEvent event,
            Context context
    ) {
        try {
            return buildResponse(
                    200,
                    objectMapper.writeValueAsString(userService.getUsers())
            );
        } catch (JsonProcessingException exception) {
            return buildResponse(
                    500,
                    "{\"message\":\"Internal server error\"}"
            );
        }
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