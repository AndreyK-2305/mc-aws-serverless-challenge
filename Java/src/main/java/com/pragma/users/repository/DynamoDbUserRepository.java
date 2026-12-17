package com.pragma.users.repository;

import com.pragma.users.model.User;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;

import java.util.List;
import java.util.Map;

public class DynamoDbUserRepository implements UserRepository {

    private final DynamoDbClient dynamoDbClient;
    private final String tableName;

    public DynamoDbUserRepository(
            DynamoDbClient dynamoDbClient,
            String tableName
    ) {
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = tableName;
    }

    @Override
    public List<User> getUsers() {

        ScanRequest request = ScanRequest.builder()
                .tableName(tableName)
                .consistentRead(true)
                .build();

        return dynamoDbClient.scanPaginator(request)
                .items()
                .stream()
                .map(this::mapToUser)
                .toList();
    }

    @Override
    public User createUser(User user) {

        Map<String, AttributeValue> item = Map.of(
                "id", AttributeValue.fromS(user.id()),
                "nombre", AttributeValue.fromS(user.nombre()),
                "email", AttributeValue.fromS(user.email())
        );

        PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .conditionExpression("attribute_not_exists(#id)")
                .expressionAttributeNames(Map.of("#id", "id"))
                .build();

        dynamoDbClient.putItem(request);

        return user;
    }

    private User mapToUser(Map<String, AttributeValue> item) {

        return new User(
                item.get("id").s(),
                item.get("nombre").s(),
                item.get("email").s()
        );
    }
}