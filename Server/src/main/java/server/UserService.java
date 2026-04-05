package server;

import model.User;
import persistence.repository.UserRepo;

public class UserService {
    private final UserRepo repo;

    public UserService(UserRepo repo) {
        this.repo = repo;
    }

    public User verifyLogin(String username, String password) {
        return repo.findUser(username, password);
    }
}