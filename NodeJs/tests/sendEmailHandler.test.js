const { test, mock } = require("node:test");
const assert = require("node:assert/strict");

const {
    createHandler
} = require("../src/handlers/sendEmailHandler");

function setUp() {

    const publisher = {
        publish: mock.fn(async () => ({
            MessageId: "sns-message-1"
        }))
    };

    const handler = createHandler(publisher);

    return { publisher, handler };
}

const validUser = {
    id: "4",
    nombre: "Kevin",
    email: "kevin@example.com"
};

function createEvent(...users) {

    return {
        Records: users.map((user, index) => ({
            messageId: `message-${index + 1}`,
            body: JSON.stringify(user)
        }))
    };
}

test("should publish user notification successfully", async () => {

    // Arrange
    const { publisher, handler } = setUp();

    const event = createEvent(validUser);

    // Act
    await handler(event);

    // Assert
    assert.equal(publisher.publish.mock.callCount(), 1);

    assert.deepEqual(
        publisher.publish.mock.calls[0].arguments,
        [validUser]
    );
});

test("should process multiple SQS messages", async () => {

    // Arrange
    const { publisher, handler } = setUp();

    const secondUser = {
        id: "5",
        nombre: "Maria",
        email: "maria@example.com"
    };

    const event = createEvent(validUser, secondUser);

    // Act
    await handler(event);

    // Assert
    assert.equal(publisher.publish.mock.callCount(), 2);

    assert.deepEqual(
        publisher.publish.mock.calls[0].arguments,
        [validUser]
    );

    assert.deepEqual(
        publisher.publish.mock.calls[1].arguments,
        [secondUser]
    );
});

test("should reject invalid SQS event", async () => {

    const { publisher, handler } = setUp();

    await assert.rejects(
        () => handler({}),
        /Invalid SQS event/
    );

    assert.equal(publisher.publish.mock.callCount(), 0);
});

test("should reject invalid JSON message", async () => {

    const { publisher, handler } = setUp();

    const event = {
        Records: [
            {
                messageId: "message-1",
                body: "{invalid-json}"
            }
        ]
    };

    await assert.rejects(
        () => handler(event),
        SyntaxError
    );

    assert.equal(publisher.publish.mock.callCount(), 0);
});

test("should reject user with missing fields", async () => {

    const { publisher, handler } = setUp();

    const event = createEvent({
        id: "4",
        nombre: "Kevin"
    });

    await assert.rejects(
        () => handler(event),
        /Invalid user event/
    );

    assert.equal(publisher.publish.mock.callCount(), 0);
});

test("should reject invalid user email", async () => {

    const { publisher, handler } = setUp();

    const event = createEvent({
        ...validUser,
        email: "invalid-email"
    });

    await assert.rejects(
        () => handler(event),
        /Invalid user event/
    );

    assert.equal(publisher.publish.mock.callCount(), 0);
});

test("should handle empty SQS records", async () => {

    const { publisher, handler } = setUp();

    await handler({ Records: [] });

    assert.equal(publisher.publish.mock.callCount(), 0);
});

test("should propagate SNS publication failure", async () => {

    const { publisher, handler } = setUp();

    publisher.publish.mock.mockImplementation(
        async () => {
            throw new Error("SNS unavailable");
        }
    );

    await assert.rejects(
        () => handler(createEvent(validUser)),
        /SNS unavailable/
    );

    assert.equal(publisher.publish.mock.callCount(), 1);
});