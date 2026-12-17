class UserService {

    constructor(userRepository) {
        this.userRepository = userRepository;
    }

    async updateUser(id, data) {
        return await this.userRepository.updateUser(id, data);
    }

    async deleteUser(id) {
        return await this.userRepository.deleteUser(id);
    }
}

module.exports = UserService;