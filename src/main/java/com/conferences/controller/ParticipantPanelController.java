package com.conferences.controller;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;
import com.conferences.DAO.ConferencesDAO;
import com.conferences.DAO.RegistrationsDAO;
import com.conferences.service.*;
import com.conferences.model.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class ParticipantPanelController implements Initializable
{
    @FXML private Label bannerTitleLabel;
    @FXML private Label bannerSubtitleLabel;
    @FXML private Label welcomeLabel;
    @FXML private Label languageLabel;
    @FXML private ComboBox<String> languageComboBox;
    @FXML private Button logoutButton;

    @FXML private TableView<Conference> tableConferences;
    @FXML private TableColumn<Conference, Integer> colId;
    @FXML private TableColumn<Conference, String> colTitle;
    @FXML private TableColumn<Conference, Integer> colCapacity;
    @FXML private TableColumn<Conference, String> colStartTime;
    @FXML private TableColumn<Conference, String> colEndTime;
    @FXML private TableColumn<Conference, String> colLocation;
    @FXML private TableColumn<Conference, Integer> colConfirmed;
    @FXML private TableColumn<Conference, Integer> colWaitlist;
    @FXML private TableColumn<Conference, Integer> colAvailableSeats;
    @FXML private TableColumn<Conference, String> colFull;

    @FXML private Button refreshButton;
    @FXML private Button registerButton;
    @FXML private Button cancelButton;
    @FXML private Button confirmedButton;
    @FXML private Button waitlistedButton;

    private final ConferenceServices service = new ConferenceServices();
    private final ConferencesDAO conferencesDAO = new ConferencesDAO();
    private final RegistrationsDAO registrationsDAO = new RegistrationsDAO();
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private RegistrationsServices registrationService = new RegistrationsServices();

    //0= all conferences, 1= user confirmed , 2= user waitlisted

    private int viewMode =0;
    private boolean updLangCombo = false;
    private final Map<String, Locale> languageMap = new LinkedHashMap<>();
    
    @Override
    @FXML public void initialize(URL url, ResourceBundle bundle)
    {
        languageMap.put("English", Locale.ENGLISH);
        languageMap.put("Français", Locale.FRENCH);
        languageComboBox.getItems().setAll(languageMap.keySet());
        syncLanguageComboSelection();
        applyLocalization();
        if(!UserSession.isLoggedIn() || !UserSession.isParticipant())
        {
            Platform.runLater(() -> {
                service.alertMessage(LocalizationManager.get("participant.alert.unauthorized"), Alert.AlertType.ERROR);                try{
                    goToLogPage(null);
                } catch(Exception e){
                    logger.log(Level.SEVERE, "Error Redirecting to login page.", e);
                }
            });
            return;
        }

        setupTableColumns();
        reloadQuietly();
    }

    private void setupTableColumns()
    {
        colId.setCellValueFactory(new PropertyValueFactory<>("conferenceID"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colConfirmed.setCellValueFactory(new PropertyValueFactory<>("confirmed"));
        colWaitlist.setCellValueFactory(new PropertyValueFactory<>("waitlisted"));
        colAvailableSeats.setCellValueFactory(new PropertyValueFactory<>("available"));
        colFull.setCellValueFactory(new PropertyValueFactory<>("fullStatus"));

        colStartTime.setCellValueFactory(cell -> new SimpleStringProperty(formatDate(cell.getValue().getStartDateTime())));
        colEndTime.setCellValueFactory(cell -> new SimpleStringProperty(formatDate(cell.getValue().getEndDateTime())));
        colLocation.setCellValueFactory(cell -> new SimpleStringProperty(formatLocation(cell.getValue().getLocation())));
    }

    private String formatDate(LocalDateTime dt) 
    {
        if (dt == null)
        {
            return "";
        } 
        else 
        {
            return dt.format(DATE_FORMATTER);
        }
    }

    private String formatLocation(String loc) 
    {
        if (loc == null || loc.isBlank()) 
        {
            return "-";
        } 
        else 
        {
            return loc;
        }
    }

    private void loadData() throws SQLException
    {
        User currentUser = UserSession.getCurrentUser(); 
        if(currentUser == null)
        {
            return;
        }     

        List<Conference> allConferences = conferencesDAO.getAllConferences();
        List<Registration> userRegistrations = registrationsDAO.getRegistrationsByUser(currentUser.getId());

        Set<Integer> confirmedConferenceIds = userRegistrations.stream()
                .filter(r -> "CONFIRMED".equalsIgnoreCase(r.getStatus()))
                .map(Registration::getConferenceId)
                .collect(Collectors.toSet());

        Set<Integer> waitlistedConferenceIds= userRegistrations.stream()
                .filter(r -> "WAITLISTED".equalsIgnoreCase(r.getStatus()))
                .map(Registration::getConferenceId)
                .collect(Collectors.toSet());

        ObservableList<Conference> displayList = FXCollections.observableArrayList();

        for(Conference c: allConferences)
        {
            int confId = c.getConferenceID();

            if(viewMode == 1 && !confirmedConferenceIds.contains(confId))
            {
                continue;
            }
            if(viewMode == 2 && !waitlistedConferenceIds.contains(confId))
            {
                continue;
            }

            int confirmed = service.getConfirmedCount(confId);
            int waitlisted = service.getWaitlistedCount(confId);
            int available = Math.max(0,service.getAvailableSeats(confId, c.getCapacity()));
            boolean isFull = service.isConferenceFull(confId, c.getCapacity());

            c.setConfirmed(confirmed);
            c.setWaitlisted(waitlisted);
            c.setAvailable(available);
            c.setFull(isFull);
            c.setFullStatus(LocalizationManager.get( isFull ? "participant.status.yes" : "participant.status.no"));

            displayList.add(c);
        }

        tableConferences.setItems(displayList);
        tableConferences.refresh();
    }

    @FXML 
    private void refreshConferences()
    {
        viewMode =0;
        updateButtonStyles();
        reloadQuietly();
    }

    private void reloadQuietly() {
    try {
        loadData();
    } catch (SQLException e) {
        logger.log(Level.SEVERE, "Error loading conferences.", e);

        service.alertMessage(
            LocalizationManager.get("participant.alert.loadError"),
            Alert.AlertType.ERROR
        );
    }
}


    //Methods
    @FXML
    private void cancelRegistration(){
        Conference selected = tableConferences.getSelectionModel().getSelectedItem();
        if(selected == null){
            service.alertMessage(LocalizationManager.get("participant.alert.selectToCancel"), Alert.AlertType.WARNING);
            return;
        }

        User user = UserSession.getCurrentUser();
        if(user == null || !UserSession.isParticipant()){
            return;
        }

        try{
            String result = registrationService.cancelRegistration(user.getId(), selected.getConferenceID());
            registrationService.cancellationAlert(result);
            reloadQuietly();
        }catch(SQLException e){
            logger.log(Level.SEVERE, "Error cancelling registration.", e);
            registrationService.cancellationAlert("FAILED");
        }


    }

    //@SuppressWarnings("unused")
    @FXML private void register(){
        Conference selected = tableConferences.getSelectionModel().getSelectedItem();
        if(selected == null){
            service.alertMessage(LocalizationManager.get("participant.alert.selectConference"), Alert.AlertType.WARNING);
            return;
        }
        User user = UserSession.getCurrentUser();
        if(user == null || !UserSession.isParticipant()){
            return;
        }

        try{
            String result = registrationService.registerParticipant(user.getId(), selected.getConferenceID());
            registrationService.registrationAlert(result);
            reloadQuietly();
        }catch(SQLException e){
            logger.log(Level.SEVERE, "Error registering participant.", e);
            registrationService.registrationAlert("FAILED");
        }
    }

    // These first 2 will change a flag int (will add later) and that will change the sql in loadData().
    //@SuppressWarnings("unused")
    @FXML private void listConfirmed()
    {
        viewMode = 1;
        updateButtonStyles();
        reloadQuietly();
    }
    //@SuppressWarnings("unused")
    @FXML 
    private void listWaitlisted()
    {
        viewMode = 2;
        updateButtonStyles();
        reloadQuietly();
    }
    //@SuppressWarnings("unused")
    @FXML
private void changeLanguage(){
    if(updLangCombo){
        return;
    }

    String sel = languageComboBox.getValue();
    Locale chosenLocal = languageMap.getOrDefault(sel, Locale.ENGLISH);

    LocalizationManager.setLocale(chosenLocal);

    System.out.println("Selected language: " + sel);
    System.out.println("Current locale: " + LocalizationManager.getLocale());

    switchScene(null, "/view/ParticipantPanelView.fxml");
}

    private void applyLocalization(){
        // item.setText(LocalizationManager.get("id.label"));
        User user = UserSession.getCurrentUser();

        if(user != null){
            welcomeLabel.setText(MessageFormat.format(LocalizationManager.get("participant.welcome"),user.getFullName()));
        }
    }

    private void goToLogPage(ActionEvent event) 
    {
        switchScene(event, "/view/LoginView.fxml");
    }

   @FXML
    private void handleLogout(ActionEvent event){
        UserSession.clearSession();
        switchScene(event, "/view/LoginView.fxml");
    }

    private void switchScene(ActionEvent event, String fxmlPath)
    {
        try
        {
            URL fxmlURL = getClass().getResource(fxmlPath);
            FXMLLoader loader = new FXMLLoader(fxmlURL,LocalizationManager.getBundle());
            Parent root = loader.load();
            Stage stage = (Stage) tableConferences.getScene().getWindow();
            Scene currentScene = stage.getScene();
            if(currentScene == null)
            {
                stage.setScene(new Scene(root));
            }
            else
            {
                currentScene.setRoot(root);
            }
            stage.setTitle(LocalizationManager.get("app.title"));
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }
    private void syncLanguageComboSelection()
    {
        updLangCombo = true;
        if(Locale.FRENCH.getLanguage().equals(LocalizationManager.getLocale().getLanguage()))
        {
            languageComboBox.setValue("Français");
        }
        else
        {
          languageComboBox.setValue("English");
        }

        updLangCombo = false;
    }

    private void updateButtonStyles(){
        confirmedButton.setStyle("");
        waitlistedButton.setStyle("");

        if(viewMode == 1){
            confirmedButton.setStyle("-fx-background-color: #9e1128; -fx-text-fill: white;");
        }else if(viewMode == 2){
            waitlistedButton.setStyle("-fx-background-color: #9e1128; -fx-text-fill: white;");
        }
    }

}
