const { test, mock } = require("node:test");
const assert = require("node:assert/strict");

const { createHandler } = require("../src/handlers/updateUserHandler");
const UserService = require("../src/services/userService");

function setUp() {

    const repository = {
        updateUser: mock.fn()
    };

    const service = new UserService(repository);
    const handler = createHandler(service);

    return { repository, handler };
}

test("should update user successfully", async () => {

    // Arrange
    const { repository, handler } = setUp();

    const expectedUser = {
        id: "1",
        nombre: "Juan Actualizado",
        email: "nuevo@example.com"
    };

    repository.updateUser.mock.mockImplementation(
        async () => expectedUser
    );

    const data = {
        nombre: "Juan Actualizado",
        email: "nuevo@example.com"
    };

    const event = {
        pathParameters: { id: "1" },
        body: JSON.stringify(data)
    };

    // Act
    const response = await handler(event);

    // Assert
    assert.equal(response.statusCode, 200);
    assert.deepEqual(JSON.parse(response.body), expectedUser);

    assert.equal(repository.updateUser.mock.callCount(), 1);
    assert.deepEqual(
        repository.updateUser.mock.calls[0].arguments,
        ["1", data]
    );
});

test("should reject non-existing user", async () => {

    const { repository, handler } = setUp();

    repository.updateUser.mock.mockImplementation(
        async () => null
    );

    const event = {
        pathParameters: { id: "999" },
        body: JSON.stringify({
            nombre: "Kevin",
            email: "kevin@example.com"
        })
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 404);
    assert.equal(repository.updateUser.mock.callCount(), 1);
});

test("should reject missing ID", async () => {

    const { repository, handler } = setUp();

    const response = await handler({});

    assert.equal(response.statusCode, 400);
    assert.equal(repository.updateUser.mock.callCount(), 0);
});

test("should reject invalid email", async () => {

    const { repository, handler } = setUp();

    const event = {
        pathParameters: { id: "1" },
        body: JSON.stringify({
            nombre: "Kevin",
            email: "invalid-email"
        })
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
    assert.equal(repository.updateUser.mock.callCount(), 0);
});

test("should reject invalid JSON", async () => {

    const { repository, handler } = setUp();

    const event = {
        pathParameters: { id: "1" },
        body: "{invalid-json}"
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
    assert.equal(repository.updateUser.mock.callCount(), 0);
});

test("should reject empty body", async () => {

    const { repository, handler } = setUp();

    const event = {
        pathParameters: { id: "1" }
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
    assert.equal(repository.updateUser.mock.callCount(), 0);
});

test("should handle repository errors", async () => {

    const { repository, handler } = setUp();

    repository.updateUser.mock.mockImplementation(async () => {
        throw new Error("Database unavailable");
    });

    const event = {
        pathParameters: { id: "1" },
        body: JSON.stringify({
            nombre: "Kevin",
            email: "kevin@example.com"
        })
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 500);
});