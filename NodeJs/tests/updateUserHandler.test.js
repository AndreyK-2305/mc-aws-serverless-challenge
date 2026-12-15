const { test } = require("node:test");
const assert = require("node:assert/strict");

const { handler } = require("../src/handlers/updateUserHandler");

test("should update user successfully", async () => {
    // Arrange
    const event = {
        pathParameters: { id: "1" },
        body: JSON.stringify({
            nombre: "Juan Actualizado",
            email: "nuevo@example.com"
        })
    };

    // Act
    const response = await handler(event);

    // Assert
    const body = JSON.parse(response.body);

    assert.equal(response.statusCode, 200);
    assert.equal(body.id, "1");
    assert.equal(body.nombre, "Juan Actualizado");
    assert.equal(body.email, "nuevo@example.com");
});

test("should reject non-existing user", async () => {
    const event = {
        pathParameters: { id: "999" },
        body: JSON.stringify({
            nombre: "Kevin",
            email: "kevin@example.com"
        })
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 404);
});

test("should reject missing ID", async () => {
    const response = await handler({});

    assert.equal(response.statusCode, 400);
});

test("should reject invalid email", async () => {
    const event = {
        pathParameters: { id: "1" },
        body: JSON.stringify({
            nombre: "Kevin",
            email: "invalid-email"
        })
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
});

test("should reject invalid JSON", async () => {
    const event = {
        pathParameters: { id: "1" },
        body: "{invalid-json}"
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
});

test("should reject empty body", async () => {
    const event = {
        pathParameters: { id: "1" }
    };

    const response = await handler(event);

    assert.equal(response.statusCode, 400);
});