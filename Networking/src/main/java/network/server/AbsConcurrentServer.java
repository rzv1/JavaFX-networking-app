package network.server;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

public abstract class AbsConcurrentServer extends AbstractServer{
    private static final Logger logger = LogManager.getLogger(AbsConcurrentServer.class);

    public AbsConcurrentServer(int port) {
        super(port);
        logger.debug("Concurrent AbstractServer");
    }

    /**
     * Processes a request from a client by creating a new thread for each client.
     * 
     * @param client The socket connection to the client.
     */
    @Override
    protected void processRequest(Socket client) {
        Thread tw = createWorker(client);
        tw.start();
    }

    /**
     * Creates a new thread to handle the request.
     * 
     * @param client The socket connection to the client.
     * @return A thread that handles the request.
     */
    protected abstract Thread createWorker(Socket client);
}
