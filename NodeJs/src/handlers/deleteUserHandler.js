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

function createHandler(userService) {

    return async (event) => {

        const id = event?.pathParameters?.id;

        if (!id || !id.trim()) {
            return buildResponse(400, {
                message: "User ID is required"
            });
        }

        try {
            const deleted = await userService.deleteUser(id);

            if (!deleted) {
                return buildResponse(404, {
                    message: "User not found"
                });
            }

            return {
                statusCode: 204
            };

        } catch (error) {

            console.error("Error deleting user:", error.name);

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

        if (defaultHandler === null || defaultHandler === undefined) {
            defaultHandler = createHandler(createUserService());
        }

        return defaultHandler(event);
    }
};