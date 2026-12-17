const {
    createUserService
} = require("../config/beanConfiguration");

function buildResponse(statusCode, body) {
    return {
        statusCode,
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(body)
    };
}

function isValidUser(data) {
    return data !== null
        && typeof data === "object"
        && typeof data.nombre === "string"
        && data.nombre.trim().length > 0
        && typeof data.email === "string"
        && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email);
}

function createHandler(userService) {

    return async (event) => {

        const id = event?.pathParameters?.id;

        if (!id || !id.trim()) {
            return buildResponse(400, {
                message: "User ID is required"
            });
        }

        if (!event.body || !event.body.trim()) {
            return buildResponse(400, {
                message: "Body is required"
            });
        }

        let data;

        try {
            data = JSON.parse(event.body);

        } catch {
            return buildResponse(400, {
                message: "Invalid JSON"
            });
        }

        if (!isValidUser(data)) {
            return buildResponse(400, {
                message: "Invalid user data"
            });
        }

        try {
            const user = await userService.updateUser(id, data);

            if (!user) {
                return buildResponse(404, {
                    message: "User not found"
                });
            }

            return buildResponse(200, user);

        } catch (error) {

            console.error("Error updating user:", error.name);

            return buildResponse(500, {
                message: "Internal server error"
            });
        }
    };
}

let defaultHandler;

module.exports = {

    createHandler,

    handler: async (event) => {

        defaultHandler ??= createHandler(createUserService());

        return defaultHandler(event);
    }
};