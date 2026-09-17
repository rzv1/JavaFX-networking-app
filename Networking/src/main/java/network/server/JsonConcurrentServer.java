package network.server;

import network.jsonprotocol.ClientWorker;

import services.IServices;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

/**
 * Concurrent server that handles requests using JSON protocol.
 */
public class JsonConcurrentServer extends AbsConcurrentServer {
    private IServices services;

    private static final Logger logger = LogManager.getLogger(JsonConcurrentServer.class);
    
    public JsonConcurrentServer(int port, IServices services){
        super(port);
        this.services = services;
        logger.info("JsonConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
        ClientWorker worker = new ClientWorker(services, client);
        Thread tw = new Thread(worker);
        return tw;
    }
}
