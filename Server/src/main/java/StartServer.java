import persistence.participant.ParticipantRepo;
import persistence.race.RaceRepository;
import persistence.user.UserRepo;
import persistence.utils.JdbcUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import network.server.AbstractServer;
import network.server.JsonConcurrentServer;
import network.server.ServerException;
import server.ServicesContainer;

import services.IServices;

import java.io.IOException;
import java.util.Properties;

public class StartServer {
    private static Logger logger = LogManager.getLogger(StartServer.class);

    public static void main(String[] args) {
        // Getting server properties from server.properties file
        Properties serverProps = new Properties();
        try {
            serverProps.load(StartServer.class.getResourceAsStream("/server.properties"));
        } catch (IOException e) {
            logger.error("Cannot find server.properties");
            return;
        }

        // Initializing repositories and services (singletons)
        JdbcUtils utils = new JdbcUtils(serverProps);
        ParticipantRepo participantRepo = new ParticipantRepo(utils);
        RaceRepository raceRepository = new RaceRepository(utils);
        UserRepo userRepo = new UserRepo(utils);
        IServices services = new ServicesContainer(participantRepo, raceRepository, userRepo);

        // Getting server port from server.properties file
        int serverPort = 0;
        try {
            serverPort = Integer.parseInt(serverProps.getProperty("server.port"));
        } catch (NumberFormatException e) {
            logger.error("Invalid port server.port");
        }
        logger.debug("Starting server on port: {}" + serverPort);

        // Starting the server
        AbstractServer server = new JsonConcurrentServer(serverPort, services);
        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server " + e.getMessage());
        }
    }
}
