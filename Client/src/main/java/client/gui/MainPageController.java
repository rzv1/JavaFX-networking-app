package client.gui;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import model.Participant;
import model.ParticipantDTO;
import model.RaceDTO;
import model.User;

import network.jsonprotocol.ServerProxy;

import services.AppException;
import services.IObserver;
import services.IServices;

import java.util.*;

public class MainPageController implements IObserver {
    // current stage reference
    private Stage stage;
    private Stage loginStage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setLoginStage(Stage loginStage) {
        this.loginStage = loginStage;
    }


    // Server proxy reference
    private IServices server;

    private User crtUser;
    private Set<RaceDTO> selectedRaces = new HashSet<>();

    @FXML TextField name;
    @FXML TextField age;
    @FXML Label message;
    @FXML Label message1;

    @FXML TableView<ParticipantDTO> participantTable;
    @FXML TableColumn<ParticipantDTO, String> nameColumn;
    @FXML TableColumn<ParticipantDTO, String> ageColumn;
    @FXML TableColumn<ParticipantDTO, String> noRacesColumn;

    @FXML TableView<ParticipantDTO> participantTable1;
    @FXML TableColumn<ParticipantDTO, String> nameColumn1;
    @FXML TableColumn<ParticipantDTO, String> ageColumn1;
    @FXML TableColumn<ParticipantDTO, String> noRacesColumn1;

    @FXML TableView<RaceDTO> racesTable;
    @FXML TableColumn<RaceDTO, String> styleColumn;
    @FXML TableColumn<RaceDTO, String> distanceColumn;
    @FXML TableColumn<RaceDTO, String> noParticipantsColumn;

    @FXML TableView<RaceDTO> racesTable1;
    @FXML TableColumn<RaceDTO, Integer> selectionColumn;
    @FXML TableColumn<RaceDTO, String> distanceColumn1;
    @FXML TableColumn<RaceDTO, String> styleColumn1;

    @FXML TableView<RaceDTO> racesTable2;
    @FXML TableColumn<RaceDTO, String> styleColumn2;
    @FXML TableColumn<RaceDTO, String> distanceColumn2;

    private void init(){
        List<RaceDTO> myRaces = server.getAllRaces();
        ObservableList<RaceDTO> races = FXCollections.observableArrayList(myRaces);

        racesTable.setItems(races);
        racesTable1.setItems(races);
        racesTable2.setItems(races);
        racesTable1.setSelectionModel(null);

        message.setVisible(false);
        message1.setVisible(false);

        List<ParticipantDTO> participantDTOS = server.getAllParticipants();
        ObservableList<ParticipantDTO> participants = FXCollections.observableArrayList(participantDTOS);
        participantTable1.setItems(participants);

        String css = ".table-row-cell:selected .text { -fx-fill: #003366 !important; } " +
                ".table-row-cell:selected .label { -fx-text-fill: #003366 !important; }";

        // Running CSS on a different thread to avoid freezing the UI
        Platform.runLater(() -> {
            racesTable.getScene().getStylesheets().add("data:text/css," + css);
        });
    }

    @FXML
    private void initialize(){
        if (nameColumn != null) nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().name()));
        if (ageColumn != null) ageColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().age())));
        if (noRacesColumn != null) noRacesColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().noRaces())));

        if (nameColumn1 != null) nameColumn1.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().name()));
        if (ageColumn1 != null) ageColumn1.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().age())));
        if (noRacesColumn1 != null) noRacesColumn1.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().noRaces())));

        if (distanceColumn != null) distanceColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().distance()));
        if (styleColumn != null) styleColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().style()));
        if (noParticipantsColumn != null) noParticipantsColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().noParticipants())));

        if (distanceColumn1 != null) distanceColumn1.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().distance()));
        if (styleColumn1 != null) styleColumn1.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().style()));

        if (distanceColumn2 != null) distanceColumn2.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().distance()));
        if (styleColumn2 != null) styleColumn2.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().style()));

        if (participantTable != null) participantTable.setSelectionModel(null);

        if (racesTable != null) {
            racesTable.getSelectionModel().setCellSelectionEnabled(false);
            racesTable.getSelectionModel().selectedItemProperty().addListener((ev, oldV, newV) -> {
                if(newV != null){
                    List<ParticipantDTO> participants = server.getAllParticipantsById(newV.participantsId());
                    ObservableList<ParticipantDTO> participantDTOS = FXCollections.observableArrayList(participants);
                    participantTable.setItems(participantDTOS);
                }
            });
        }

        if (participantTable1 != null) {
            participantTable1.getSelectionModel().selectedItemProperty().addListener((ev, oldV, newV) -> {
                if(newV != null){
                    List<RaceDTO> races = server.getAllRacesById(newV.raceIds());
                    selectedRaces.clear();
                    selectedRaces.addAll(races);
                    racesTable1.refresh();
                }
            });
        }

        if (racesTable2 != null) {
            racesTable2.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        }

        if (selectionColumn != null) {
            selectionColumn.setCellFactory(tc -> new TableCell<>() {
                private final CheckBox checkBox = new CheckBox();
                {
                    setAlignment(Pos.CENTER);
                }
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || getIndex() >= getTableView().getItems().size()) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        RaceDTO race = getTableView().getItems().get(getIndex());
                        checkBox.setSelected(selectedRaces.contains(race));
                        checkBox.setOnAction(e -> {
                            if (checkBox.isSelected()) {
                                selectedRaces.add(race);
                            } else {
                                selectedRaces.remove(race);
                            }
                        });
                    }
                    setGraphic(checkBox);
                }
            });
        }
    }


    @FXML
    private void logoutClick() {
        try {
            server.logout(crtUser, this);
        } catch (AppException e) {
            System.err.println(e.getMessage());
        }
        if (stage != null) {
            stage.close();
        }
        if (loginStage != null) {
            loginStage.show();
        }
    }

    @FXML
    private void addClick() throws InterruptedException {
        message.setVisible(true);
        try {
            if (Objects.equals(name.getText(), "") || Objects.equals(age.getText(), "") || Integer.parseInt(age.getText()) == 0) {
                message.setStyle("-fx-text-fill: #fff11f");
                message.setText("Invalid input!");
            } else if (racesTable2.getSelectionModel().getSelectedItems() == null) {
                message.setStyle("-fx-text-fill: #ff1111");
                message.setText("No races selected!");
            } else {
                List<RaceDTO> races = racesTable2.getSelectionModel().getSelectedItems();
                List<Long> ids = new ArrayList<>();
                races.forEach(r -> ids.add(r.id()));
                Participant p = server.saveParticipant(name.getText(), Integer.valueOf(age.getText()), ids);
                name.clear();
                age.clear();
                init();
                message.setText("Saved participant with identity number " + p.getID());
            }
        } catch (NumberFormatException e){
            message.setText("Invalid number format!");
        }
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(e -> message.setVisible(false));
        pause.play();
    }

    @FXML
    private void updateClick(){
        ParticipantDTO participant = participantTable1.getSelectionModel().getSelectedItems().getFirst();
        List<Long> ids = new ArrayList<>();
        selectedRaces.forEach(r -> ids.add(r.id()));
        server.updateParticipant(participant.id(), ids);
        init();
        message1.setText("Actualizare realizata!");
        message1.setVisible(true);
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(e -> message1.setVisible(false));
        pause.play();
    }

    public void setServer(IServices server, Stage stage) {
        this.server = (ServerProxy) server;
        this.stage = stage;
    }
    public void setCurrentUser(User u) {
        crtUser = u;
        init();
    }

    @Override
    public void update() {
        Platform.runLater(this::init);
    }

    @Override
    public void update(Object param) {
        Platform.runLater(this::init);
    }

}