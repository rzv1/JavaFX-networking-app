package client.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.AppException;
import services.IServices;

import java.awt.event.ActionEvent;

public class LoginController {
    private static final Logger logger = LogManager.getLogger(LoginController.class);
    private IServices server;
    private User crtUser;
    private MainPageController ctrl;
    private Parent root;
    private Stage oldStage;

    @FXML
    TextField user;
    @FXML
    PasswordField password;

    @FXML
    private void initialize(){}
    @FXML
    public void loginClick() {
        try {
            crtUser = new User(user.getText(), password.getText());
            server.login(crtUser, ctrl);
            logger.info("Initialize main page view for user " + crtUser);
            Stage stage = new Stage();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            ctrl.setCurrentUser(crtUser);
            stage.show();
            oldStage.hide();
        } catch (AppException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login issue");
            alert.setHeaderText("Authentication failure");
            alert.setContentText("Wrong username or pass");
            alert.showAndWait();
        }
    }

    public void setServer(IServices server, MainPageController ctrl, Parent mainRoot, Stage oldStage){
        this.server = server;
        this.ctrl = ctrl;
        this.root = mainRoot;
        this.oldStage = oldStage;
    }
}
