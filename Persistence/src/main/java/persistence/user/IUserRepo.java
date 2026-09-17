package persistence.user;

import persistence.base.IRepo;

import model.User;

public interface IUserRepo extends IRepo<User, Long> {
    User findUser(String user, String pass);
}
