const {
    UpdateCommand,
    DeleteCommand
} = require("@aws-sdk/lib-dynamodb");

class DynamoDbUserRepository {

    constructor(documentClient, tableName) {
        this.documentClient = documentClient;
        this.tableName = tableName;
    }

    async updateUser(id, data) {

        const command = new UpdateCommand({
            TableName: this.tableName,

            Key: {
                id: id
            },

            UpdateExpression: "SET #nombre = :nombre, #email = :email",

            ConditionExpression: "attribute_exists(#id)",

            ExpressionAttributeNames: {
                "#id": "id",
                "#nombre": "nombre",
                "#email": "email"
            },

            ExpressionAttributeValues: {
                ":nombre": data.nombre,
                ":email": data.email
            },

            ReturnValues: "ALL_NEW"
        });

        try {
            const response = await this.documentClient.send(command);

            return response.Attributes;

        } catch (error) {
            if (error.name === "ConditionalCheckFailedException") {
                return null;
            }

            throw error;
        }
    }

    async deleteUser(id) {

        const command = new DeleteCommand({
            TableName: this.tableName,

            Key: {
                id: id
            },

            ConditionExpression: "attribute_exists(#id)",

            ExpressionAttributeNames: {
                "#id": "id"
            }
        });

        try {
            await this.documentClient.send(command);

            return true;

        } catch (error) {
            if (error.name === "ConditionalCheckFailedException") {
                return false;
            }

            throw error;
        }
    }
}

module.exports = DynamoDbUserRepository;