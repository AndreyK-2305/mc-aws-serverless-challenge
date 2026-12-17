package com.pragma.users.config;

import com.pragma.users.repository.DynamoDbUserRepository;
import com.pragma.users.repository.UserRepository;
import com.pragma.users.service.UserService;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import com.pragma.users.messaging.UserEventPublisher;
import com.pragma.users.messaging.SqsUserEventPublisher;
import software.amazon.awssdk.services.sqs.SqsClient;

public final class BeanConfiguration {

    private BeanConfiguration() {
    }

    public static UserService userService() {

        DynamoDbClient client = DynamoDbClient.create();

        UserRepository repository = new DynamoDbUserRepository(
                client,
                System.getenv("USERS_TABLE")
        );

        return new UserService(repository);
    }

    public static UserEventPublisher userEventPublisher() {

        SqsClient client = SqsClient.create();

        return new SqsUserEventPublisher(
                client,
                System.getenv("USERS_QUEUE_URL")
        );
    }
}