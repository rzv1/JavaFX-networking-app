package persistence.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.util.Properties;

public class JdbcUtils {
    private final String url;
    private final String username;
    private final String password;
    private Connection instance = null;
    private static final Logger logger = LogManager.getLogger(JdbcUtils.class);
    public JdbcUtils(Properties props){
        url = props.getProperty("jdbc.url");
        username = props.getProperty("jdbc.username");
        password = props.getProperty("jdbc.password");
    }

    /**
     * Creates a new connection using DriverManager.
     * 
     * @return the connection
     */
    private Connection getNewConnection(){
        logger.traceEntry();
        Connection connection = null;
        try{
            if(username != null && password != null){
                logger.info("Starting connection with credentials and url: " + url);
                connection = DriverManager.getConnection(url, username, password);
            }
            if(url != null) {
                logger.info("Starting connection with url: " + url);
                connection = DriverManager.getConnection(url);
            }
        } catch (SQLException e){
            System.err.println(e.getMessage());
        }
        logger.traceExit();
        return connection;
    }

    /**
     * Gets the connection.
     * 
     * @return the connection
     */
    public Connection getConnection(){
        if(instance == null){
            logger.info("Starting a new connection");
            instance = getNewConnection();
        }
        logger.info("Got the connection " + instance);
        return instance;
    }
}
