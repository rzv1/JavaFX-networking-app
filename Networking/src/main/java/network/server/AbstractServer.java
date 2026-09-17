package network.server;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

import java.net.ServerSocket;
import java.net.Socket;

public abstract class AbstractServer {
    private final int port;
    // Server socket which will listen for incoming requests.
    private ServerSocket server = null;

    private static final Logger logger = LogManager.getLogger(AbstractServer.class);

    public AbstractServer(int port){
        this.port = port;
    }

    /**
     * Starts the server and listens for incoming requests.
     * @throws ServerException If the server cannot be started.
     */
    public void start() throws ServerException {
        try {
            server = new ServerSocket(port);
            while(true) {
                logger.info("Waiting for clients...");
                Socket client = server.accept();
                logger.info("Client connected...");
                processRequest(client);
            }
        } catch (IOException e) {
            throw new ServerException("Startinig server error", e);
        } finally {
            stop();
        }
    }

    /**
     * Processes a request from a client.
     * @param client The socket connection to the client.
     */
    protected abstract void processRequest(Socket client);
    
    /**
     * Stops the server.
     * @throws ServerException If the server cannot be stopped.
     */
    public void stop() throws ServerException {
        try {
            server.close();
        } catch (IOException e) {
            throw new ServerException("Closing server error ", e);
        }
    }
}
