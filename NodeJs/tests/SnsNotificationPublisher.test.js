const { test, mock } = require("node:test");
const assert = require("node:assert/strict");

const {
    PublishCommand
} = require("@aws-sdk/client-sns");

const SnsNotificationPublisher = require(
    "../src/messaging/snsNotificationPublisher"
);

const TOPIC_ARN =
    "arn:aws:sns:us-east-2:123456789012:users-notifications-test";

const validUser = {
    id: "4",
    nombre: "Kevin",
    email: "kevin@example.com"
};

function setUp() {

    const snsClient = {
        send: mock.fn(async () => ({
            MessageId: "sns-message-1"
        }))
    };

    const publisher = new SnsNotificationPublisher(
        snsClient,
        TOPIC_ARN
    );

    return { snsClient, publisher };
}

test("should publish notification with user information", async () => {

    // Arrange
    const { snsClient, publisher } = setUp();

    // Act
    const response = await publisher.publish(validUser);

    // Assert
    assert.equal(snsClient.send.mock.callCount(), 1);

    const command =
        snsClient.send.mock.calls[0].arguments[0];

    assert.ok(command instanceof PublishCommand);

    assert.equal(command.input.TopicArn, TOPIC_ARN);

    assert.equal(
        command.input.Subject,
        "Nuevo usuario registrado"
    );

    assert.equal(
        command.input.Message,
        [
            "Se ha registrado un nuevo usuario.",
            "",
            "ID: 4",
            "Nombre: Kevin",
            "Email: kevin@example.com"
        ].join("\n")
    );

    assert.equal(
        response.MessageId,
        "sns-message-1"
    );
});

test("should propagate SNS client errors", async () => {

    // Arrange
    const { snsClient, publisher } = setUp();

    snsClient.send.mock.mockImplementation(
        async () => {
            throw new Error("SNS unavailable");
        }
    );

    // Act & Assert
    await assert.rejects(
        () => publisher.publish(validUser),
        /SNS unavailable/
    );

    assert.equal(snsClient.send.mock.callCount(), 1);
});