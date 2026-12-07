package com.conferences.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.time.format.DateTimeFormatter;

import com.conferences.model.Conference;
import com.conferences.model.DatabaseConnection;
import com.conferences.model.LocalizationManager;
import com.conferences.model.UserSession;
import com.conferences.service.ApplicationLogger;
import com.conferences.service.ConferenceServices;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.stage.Window;

public class ParticipantPanelController implements Initializable
{
    @FXML private TableView<Conference> tableConferences;
    @FXML private TableColumn<Conference, Integer> colId;
    @FXML private TableColumn<Conference, String> colTitle;
    @FXML private TableColumn<Conference, Integer> colCapacity;
    @FXML private TableColumn<Conference, LocalDateTime> colStartTime;
    @FXML private TableColumn<Conference, LocalDateTime> colEndTime;
    @FXML private TableColumn<Conference, String> colLocation;
    @FXML private ComboBox<String> languageComboBox;

    private final ConferenceServices service = new ConferenceServices();
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private int SQLStatementFlag = 0;
    private boolean updLangCombo = false;
    private final Map<String, Locale> languageMap = new LinkedHashMap<>();
    
    @Override
    @FXML public void initialize(URL url, ResourceBundle bundle)
    {
        languageMap.put("English", Locale.ENGLISH);
        languageMap.put("Français", Locale.FRENCH);
        syncLanguageComboSelection();
        applyLocalization();
        if(!UserSession.isLoggedIn())
        {
            Platform.runLater(() -> {
                service.alertMessage(LocalizationManager.get("alert.isLoggedIn"), Alert.AlertType.ERROR);
                try{
                    goToLogPage();
                } catch(Exception e){
                    logger.log(Level.SEVERE, "Redirecting to loggin page.", e);
                }
            });
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("conferenceID"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colStartTime.setCellValueFactory(new PropertyValueFactory<>("startDateTime"));
        colEndTime.setCellValueFactory(new PropertyValueFactory<>("endDateTime"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));

        try {loadData();} 
        catch (SQLException e) {System.err.print(e);}
    }

    private void loadData() throws SQLException
    {
        ObservableList<Conference> dList = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Conferences";
        switch (SQLStatementFlag){
            case 0 -> sql = "SELECT * FROM Conferences";
            case 1 -> sql = """
                SELECT * 
                FROM Conferences LEFT JOIN Registrations ON Conferences.C_ID = Registrations.C_ID
                WHERE (Status = CONFIRMED) AND (U_ID ="""+UserSession.getCurrentUser().getId()+");";
            case 2 -> sql = """
                SELECT * 
                FROM Conferences LEFT JOIN Registrations ON Conferences.C_ID = Registrations.C_ID
                WHERE (Status = WAITLISTED) AND (U_ID ="""+UserSession.getCurrentUser().getId()+");";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
            {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                while (rs.next())
                {
                    int id = rs.getInt("C_ID");
                    String title = rs.getString("Title");
                    int cap = rs.getInt("Capacity");
                    LocalDateTime startTime = LocalDateTime.parse(rs.getString("Start_DateTime"), formatter);
                    LocalDateTime endTime = LocalDateTime.parse(rs.getString("End_DateTime"), formatter);
                    String location = rs.getString("Location");

                    dList.add(new Conference(id, title, cap, startTime, endTime, location));
                }
                tableConferences.setItems(dList);

            } catch(SQLException e){throw e;}
    }


    //Methods
    @FXML
    @SuppressWarnings("unused")
    private void cancel(){
        Stage s = (Stage) tableConferences.getScene().getWindow();
        s.close();
    }

    @SuppressWarnings("unused")
    @FXML private void register(){}

    // These first 2 will change a flag int (will add later) and that will change the sql in loadData().
    @SuppressWarnings("unused")
    @FXML private void listConfirmed(){SQLStatementFlag=1;}
    @SuppressWarnings("unused")
    @FXML private void listWaitlisted(){SQLStatementFlag=2;}
    @SuppressWarnings("unused")
    @FXML private void changeLanguage(){
        if (updLangCombo){return;}
        String sel = languageComboBox.getValue();
        Locale chosenLocal = languageMap.getOrDefault(sel, Locale.ENGLISH);
        LocalizationManager.setLocale(chosenLocal);
        applyLocalization();
    }

    private void applyLocalization(){
        // item.setText(LocalizationManager.get("id.label"));
    }

    private void goToLogPage() throws Exception{
        closeChildWindows();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginView.fxml"), LocalizationManager.getBundle());
        Parent r = loader.load();
        Stage stage = (Stage) tableConferences.getScene().getWindow();
        stage.setScene(new Scene(r));
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.setTitle(LocalizationManager.get("app.title"));
    }
    private void closeChildWindows(){
        Window owner = tableConferences.getScene().getWindow();
        for(Window w : List.copyOf(Window.getWindows())){
            if(w instanceof Stage s){
                if (s.getOwner() == owner){
                    s.close();
                }
            }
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

}
