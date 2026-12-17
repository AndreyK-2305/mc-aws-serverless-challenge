const { test, mock } = require("node:test");
const assert = require("node:assert/strict");

const { createHandler } = require("../src/handlers/deleteUserHandler");
const UserService = require("../src/services/userService");

function setUp() {

    const repository = {
        deleteUser: mock.fn()
    };

    const service = new UserService(repository);
    const handler = createHandler(service);

    return { repository, handler };
}

test("should delete user successfully", async () => {

    // Arrange
    const { repository, handler } = setUp();

    repository.deleteUser.mock.mockImplementation(
        async () => true
    );

    const event = {
        pathParameters: { id: "1" }
    };

    // Act
    const response = await handler(event);

    // Assert
    assert.equal(response.statusCode, 204);
    assert.equal(response.body, undefined);

    assert.equal(repository.deleteUser.mock.callCount(), 1);

    assert.deepEqual(
        repository.deleteUser.mock.calls[0].arguments,
        ["1"]
    );
});

test("should reject non-existing user", async () => {

    const { repository, handler } = setUp();

    repository.deleteUser.mock.mockImplementation(
        async () => false
    );

    const event = {
        pathParameters: { id: "999" }
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 404);

    assert.equal(
        JSON.parse(response.body).message,
        "User not found"
    );

    assert.equal(repository.deleteUser.mock.callCount(), 1);
});

test("should reject missing ID", async () => {

    const { repository, handler } = setUp();

    const response = await handler({});

    assert.equal(response.statusCode, 400);
    assert.equal(repository.deleteUser.mock.callCount(), 0);
});

test("should reject blank ID", async () => {

    const { repository, handler } = setUp();

    const event = {
        pathParameters: { id: " " }
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
    assert.equal(repository.deleteUser.mock.callCount(), 0);
});

test("should handle repository errors", async () => {

    const { repository, handler } = setUp();

    repository.deleteUser.mock.mockImplementation(async () => {
        throw new Error("Database unavailable");
    });

    const event = {
        pathParameters: { id: "1" }
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 500);
});