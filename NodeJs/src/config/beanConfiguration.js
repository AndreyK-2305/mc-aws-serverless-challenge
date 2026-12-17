const {
    DynamoDBClient
} = require("@aws-sdk/client-dynamodb");

const {
    DynamoDBDocumentClient
} = require("@aws-sdk/lib-dynamodb");

const {
    SNSClient
} = require("@aws-sdk/client-sns");

const DynamoDbUserRepository = require(
    "../repositories/dynamoDbUserRepository"
);

const UserService = require(
    "../services/userService"
);

const SnsNotificationPublisher = require(
    "../messaging/snsNotificationPublisher"
);

function createUserService() {

    const client = new DynamoDBClient({});

    const documentClient = DynamoDBDocumentClient.from(client);

    const repository = new DynamoDbUserRepository(
        documentClient,
        process.env.USERS_TABLE
    );

    return new UserService(repository);
}

function createNotificationPublisher() {

    const client = new SNSClient({});

    return new SnsNotificationPublisher(
        client,
        process.env.USERS_NOTIFICATIONS_TOPIC_ARN
    );
}

module.exports = {
    createUserService,
    createNotificationPublisher
};