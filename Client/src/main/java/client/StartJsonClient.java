package client;

import client.gui.LoginController;
import client.gui.MainPageController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import network.jsonprotocol.ServicesJsonProxy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.IServices;

import java.io.IOException;
import java.util.Properties;

public class StartJsonClient extends Application {
    private static Logger logger = LogManager.getLogger(StartJsonClient.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        logger.info("Client started");
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartJsonClient.class.getResourceAsStream("/client.properties"));
        } catch (IOException e) {
            logger.error("Cannot find client.properties {}" + e);
            return;
        }

        String serverIP=clientProps.getProperty("server.host");
        int serverPort = 55555;
        try {
            serverPort = Integer.parseInt(clientProps.getProperty("server.port"));
        } catch (NumberFormatException e) {
            logger.error("Wrong port number {}", e.getMessage());
        }
        logger.info("Using server IP {}", serverIP);
        logger.info("Using server port {}", serverPort);
        IServices server = new ServicesJsonProxy(serverIP, serverPort);

        FXMLLoader loader = new FXMLLoader(StartJsonClient.class.getClassLoader().getResource("login-page.fxml"));
        Parent root = loader.load();
        LoginController ctrl = loader.getController();
        FXMLLoader loader1 = new FXMLLoader(StartJsonClient.class.getClassLoader().getResource("main-page.fxml"));
        Parent root1 = loader1.load();
        MainPageController ctrl1 = loader1.getController();
        ctrl1.setServer(server, primaryStage);
        ctrl.setServer(server, ctrl1, root1, primaryStage);
        primaryStage.setTitle("Swimming contest");
        primaryStage.setScene(new Scene(root, 300, 300));
        primaryStage.show();
    }
}
