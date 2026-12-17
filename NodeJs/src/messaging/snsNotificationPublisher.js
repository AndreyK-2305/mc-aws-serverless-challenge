const {
    PublishCommand
} = require("@aws-sdk/client-sns");

class SnsNotificationPublisher {

    constructor(snsClient, topicArn) {
        this.snsClient = snsClient;
        this.topicArn = topicArn;
    }

    async publish(user) {

        const command = new PublishCommand({

            TopicArn: this.topicArn,

            Subject: "Nuevo usuario registrado",

            Message: [
                "Se ha registrado un nuevo usuario.",
                "",
                `ID: ${user.id}`,
                `Nombre: ${user.nombre}`,
                `Email: ${user.email}`
            ].join("\n")

        });

        return await this.snsClient.send(command);
    }
}

module.exports = SnsNotificationPublisher;