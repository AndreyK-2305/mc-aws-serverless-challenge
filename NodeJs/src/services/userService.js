const users = Object.freeze([
    Object.freeze({
        id: "1",
        nombre: "Juan Perez",
        email: "juan@example.com"
    }),
    Object.freeze({
        id: "2",
        nombre: "Maria Garcia",
        email: "maria@example.com"
    }),
    Object.freeze({
        id: "3",
        nombre: "Carlos Lopez",
        email: "carlos@example.com"
    })
]);

function updateUser(id, data) {
    const user = users.find(user => user.id === id);

    if (!user) {
        return null;
    }

    return {
        id: user.id,
        nombre: data.nombre,
        email: data.email
    };
}

function deleteUser(id) {
    return users.some(user => user.id === id);
}

module.exports = {
    updateUser,
    deleteUser
};