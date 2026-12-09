package com.conferences.service;

import com.conferences.DAO.ConferencesDAO;
import com.conferences.DAO.RegistrationsDAO;
import com.conferences.model.Conference;
import com.conferences.model.Registration;
import java.text.MessageFormat;
import com.conferences.model.LocalizationManager;
import javafx.scene.control.Alert;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class RegistrationsServices {

    private ConferencesDAO cdb = new ConferencesDAO();
    private RegistrationsDAO rdb = new RegistrationsDAO();
    private ConferenceServices service = new ConferenceServices();

    public boolean isAlreadyRegistered(int userID, int conferenceID) throws SQLException{
        List<Registration> registrations = rdb.getRegistrationsByUser(userID);

        for(Registration r : registrations){
            if(r.getConferenceId() == conferenceID && !r.getStatus().equals("CANCELLED")){
                return true;
            }
        }

        return false;
    }

    public int getNextWaitlistPosition(int conferenceID) throws SQLException{
        return service.getWaitlistedCount(conferenceID) + 1;
    }

    public String registerParticipant(int userID, int conferenceID) throws SQLException{
        Conference conference = cdb.getConferenceByID(conferenceID);
        if(conference == null){
            return "Not Found";
        }

        if(isAlreadyRegistered(userID, conferenceID)){
            return "Already Registered";
        }
        if(service.hasSchedulingConflict(userID, conference)){
            return "Scheduling conflict";
        }

        String status;
        Integer waitlistPosition = null;

        if(service.isConferenceFull(conferenceID, conference.getCapacity())){
            status = "WAITLISTED";
            waitlistPosition = getNextWaitlistPosition(conferenceID);
        }else{
            status = "CONFIRMED";
        }

        Registration registration = new Registration(conferenceID, userID, LocalDateTime.now(), status, waitlistPosition);
        if(rdb.addRegistration(registration)){
            return status;
        }
        return "FAILED";
    }

    public String cancelRegistration(int userId, int conferenceId) throws SQLException{
        List<Registration> registrations = rdb.getRegistrationsByUser(userId);
        for(Registration r : registrations){
            if(r.getConferenceId() == conferenceId && !r.getStatus().equals("CANCELLED")){
                r.setStatus("CANCELLED");
                r.setWaitlistPosition(null);

                if(rdb.updateRegistration(r)){
                    service.promoteWaitlistedParticipants(conferenceId);
                    return "CANCELLED";
                }
                return "FAILED";
            }
        }
        return "Not registered";
    }

    public void registrationAlert(String result){
        switch(result){
            case "Already Registered":
                service.alertMessage(LocalizationManager.get("participant.alert.alreadyRegistered"), Alert.AlertType.WARNING);
                break;
            case "Scheduling conflict":
                service.alertMessage(LocalizationManager.get("participant.alert.scheduleConflict"), Alert.AlertType.WARNING);
                break;
            case "CONFIRMED":
            case "WAITLISTED":
                String status;
                if(result.equals("CONFIRMED")){
                    status = LocalizationManager.get("report.status.confirmed");
                }else{
                    status = LocalizationManager.get("report.status.waitlisted");
                }

                String message = MessageFormat.format(LocalizationManager.get("participant.alert.registerSuccess"), status);
                service.alertMessage(message, Alert.AlertType.INFORMATION);
                break;
            case "Not Found":
            case "FAILED":
            default:
                service.alertMessage(LocalizationManager.get("participant.alert.registerError"), Alert.AlertType.ERROR);
                break;
        }
    }

    public void cancellationAlert(String result){
    switch(result){
        case "CANCELLED":
            service.alertMessage(LocalizationManager.get("participant.alert.cancelSuccess"), Alert.AlertType.INFORMATION);
            break;

        case "Not registered":
            service.alertMessage(LocalizationManager.get("participant.alert.notRegistered"), Alert.AlertType.WARNING);
            break;

        case "FAILED":
        default:
            service.alertMessage(LocalizationManager.get("participant.alert.cancelError"), Alert.AlertType.ERROR);
            break;
    }
}
    
}
