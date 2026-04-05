import network.AbstractServer;
import network.JsonConcurrentServer;
import network.ServerException;
import persistence.repository.JdbcUtils;
import persistence.repository.ParticipantRepo;
import persistence.repository.RaceRepository;
import persistence.repository.UserRepo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.ServicesImpl;
import services.IServices;

import java.io.IOException;
import java.util.Properties;

public class StartJsonServer {
    private static Logger logger = LogManager.getLogger(StartJsonServer.class);
    public static void main(String[] args) {
        Properties serverProps = new Properties();
        try {
            serverProps.load(StartJsonServer.class.getResourceAsStream("/chatserver.properties"));
        } catch (IOException e) {
            logger.error("Cannot find chatserver.properties");
            return;
        }
        JdbcUtils utils = new JdbcUtils(serverProps);
        ParticipantRepo participantRepo = new ParticipantRepo(utils);
        RaceRepository raceRepository = new RaceRepository(utils);
        UserRepo userRepo = new UserRepo(utils);
        IServices services = new ServicesImpl(participantRepo, raceRepository, userRepo);
        int serverPort = 0;
        try {
            serverPort = Integer.parseInt(serverProps.getProperty("server.port"));
        } catch (NumberFormatException e) {
            logger.error("Invalid port server.port");
        }
        logger.debug("Starting server on port: {}" + serverPort);
        AbstractServer server = new JsonConcurrentServer(serverPort, services);
        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server " + e.getMessage());
        }
    }
}
