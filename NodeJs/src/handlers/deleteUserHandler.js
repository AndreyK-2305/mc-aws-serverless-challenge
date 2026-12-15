const { deleteUser } = require("../services/userService");

function buildResponse(statusCode, body) {
    return {
        statusCode,
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(body)
    };
}

module.exports.handler = async (event) => {
    const id = event?.pathParameters?.id;

    if (!id || !id.trim()) {
        return buildResponse(400, {
            message: "User ID is required"
        });
    }

    const deleted = deleteUser(id);

    if (!deleted) {
        return buildResponse(404, {
            message: "User not found"
        });
    }

    return {
        statusCode: 204
    };
};