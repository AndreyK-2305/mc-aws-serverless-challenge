const { test } = require("node:test");
const assert = require("node:assert/strict");

const { handler } = require("../src/handlers/deleteUserHandler");

test("should delete user successfully", async () => {
    // Arrange
    const event = {
        pathParameters: { id: "1" }
    };

    // Act
    const response = await handler(event);

    // Assert
    assert.equal(response.statusCode, 204);
    assert.equal(response.body, undefined);
});

test("should reject non-existing user", async () => {
    // Arrange
    const event = {
        pathParameters: { id: "999" }
    };

    // Act
    const response = await handler(event);

    // Assert
    assert.equal(response.statusCode, 404);
    assert.equal(
        JSON.parse(response.body).message,
        "User not found"
    );
});

test("should reject missing ID", async () => {
    // Arrange
    const event = {};

    // Act
    const response = await handler(event);

    // Assert
    assert.equal(response.statusCode, 400);
});

test("should reject blank ID", async () => {
    // Arrange
    const event = {
        pathParameters: { id: " " }
    };

    // Act
    const response = await handler(event);

    // Assert
    assert.equal(response.statusCode, 400);
});