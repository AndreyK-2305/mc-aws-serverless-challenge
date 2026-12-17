const {
    createNotificationPublisher
} = require("../config/beanConfiguration");

function isValidUser(user) {

    return user !== null
        && typeof user === "object"
        && typeof user.id === "string"
        && user.id.trim().length > 0
        && typeof user.nombre === "string"
        && user.nombre.trim().length > 0
        && typeof user.email === "string"
        && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(user.email);
}

function createHandler(notificationPublisher) {

    return async (event) => {

        if (!Array.isArray(event?.Records)) {
            throw new Error("Invalid SQS event");
        }

        for (const record of event.Records) {

            const user = JSON.parse(record.body);

            if (!isValidUser(user)) {
                throw new Error("Invalid user event");
            }

            await notificationPublisher.publish(user);

            console.info(
                "Notification published successfully",
                record.messageId
            );
        }
    };
}

let defaultHandler;

module.exports = {

    createHandler,

    handler: async (event) => {

        defaultHandler ??= createHandler(
            createNotificationPublisher()
        );

        return defaultHandler(event);
    }
};