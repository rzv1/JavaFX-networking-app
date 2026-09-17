package persistence.user;

import model.User;
import persistence.utils.EncryptUtils;
import persistence.utils.JdbcUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.SQLException;

/**
 * Implementation of {@link IUserRepo}.
 * Uses JdbcUtils to send querys to the database.
 * 
 * @throws SQLException if any error occurs during the SQL execution.
 * 
 * @author rzv
 */
public class UserRepo {
    private static final Logger logger = LogManager.getLogger(UserRepo.class);
    private JdbcUtils jdbc;
    public UserRepo(JdbcUtils jdbc){
        this.jdbc = jdbc;
    }

    /**
     * Executes `select * from main.user where username = ? and password = ?` and returns the user.
     * 
     * @param user username of the user to find
     * @param pass password of the user to find
     * @return the user if found, null otherwise
     * 
     * @see persistence.user.IUserRepo#findUser(java.lang.String, java.lang.String)
     */
    public User findUser(String user, String pass){
        String hashed_pass = EncryptUtils.encrypt(pass, "mpp");
        logger.info("Trying to connect with credentials: " + user + " " + hashed_pass);
        try (var stmt = jdbc.getConnection().prepareStatement("select * from main.user where username = ? and password = ?")) {
            stmt.setString(1, user);
            stmt.setString(2, hashed_pass);
            var rs = stmt.executeQuery();
            if(rs.next()){
                logger.info("User match found.");
                return new User(user,pass);
            }
        }catch (SQLException e){
            System.err.println(e.getMessage());
        }
        logger.info("Didn't find a match.");
        return null;
    }
}