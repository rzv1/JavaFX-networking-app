package client;

import client.gui.LoginController;
import client.gui.MainPageController;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import network.jsonprotocol.ServerProxy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import services.IServices;

import java.io.IOException;
import java.util.Properties;

public class StartClient extends Application {
    private static Logger logger = LogManager.getLogger(StartClient.class);

    /**    (non-Javadoc)
     * Initialize the JavaFX application.
     * @see javafx.application.Application#start(javafx.stage.Stage)
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        logger.info("Client started");
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartClient.class.getResourceAsStream("/client.properties"));
        } catch (IOException e) {
            logger.error("Cannot find client.properties {}" + e);
            return;
        }

        String serverIP=clientProps.getProperty("server.host");
        int serverPort = 55555;
        try {
            serverPort = Integer.parseInt(clientProps.getProperty("server.port"));
        } catch (NumberFormatException e) {
            logger.error("Couldn't parse port number: {}", e.getMessage());
        }
        logger.info("Using server IP ", serverIP);
        logger.info("Using server port ", serverPort);
        
        IServices server = new ServerProxy(serverIP, serverPort);

        FXMLLoader loader = new FXMLLoader(StartClient.class.getClassLoader().getResource("login-page.fxml"));
        Parent root = loader.load();
        LoginController loginController = loader.getController();

        MainPageController mainPageController = new MainPageController();
        FXMLLoader loader1 = new FXMLLoader(StartClient.class.getClassLoader().getResource("main-page.fxml"));
        loader1.setControllerFactory(param -> mainPageController);
        Parent root1 = loader1.load();


        mainPageController.setServer(server, primaryStage);
        loginController.setServer(server, mainPageController, root1, primaryStage);

        primaryStage.setTitle("Swimming contest");
        primaryStage.setScene(new Scene(root, 500, 300));
        primaryStage.show();
    }
}
