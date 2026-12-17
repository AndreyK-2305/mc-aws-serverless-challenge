const {
    DynamoDBClient
} = require("@aws-sdk/client-dynamodb");

const {
    DynamoDBDocumentClient
} = require("@aws-sdk/lib-dynamodb");

const DynamoDbUserRepository = require(
    "../repositories/dynamoDbUserRepository"
);

const UserService = require("../services/userService");

function createUserService() {

    const client = new DynamoDBClient({});

    const documentClient = DynamoDBDocumentClient.from(client);

    const repository = new DynamoDbUserRepository(
        documentClient,
        process.env.USERS_TABLE
    );

    return new UserService(repository);
}

module.exports = {
    createUserService
};