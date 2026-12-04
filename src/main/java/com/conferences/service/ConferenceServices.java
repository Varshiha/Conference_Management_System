/**
 * Provides business logic, conference validation 
 * registration calculations and reporting services.
 */
package com.conferences.service;
import java.time.LocalDateTime;
import javafx.scene.control.Alert;
import java.util.List;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.sql.SQLException;
import com.conferences.DAO.UserDAO;
import com.conferences.DAO.RegistrationsDAO;
import com.conferences.model.User;
import com.conferences.model.Registration;
import java.util.Comparator;
import com.conferences.DAO.ConferencesDAO;
import com.conferences.model.Conference;
import com.conferences.model.LocalizationManager;
import java.text.MessageFormat;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;

public class ConferenceServices {

	public String titleValidation(String title) {
		if(title == null || title.trim().isEmpty()) {
			 return LocalizationManager.get("validation.title.invalid");
		}else {
			return null;
		}
	}
	
	public String capacityValidation(String capacityText) {
		if(capacityText == null || capacityText.trim().isEmpty()){
			 return LocalizationManager.get("validation.capacity.empty");
		}
		try{
			 int cap = Integer.parseInt(capacityText.trim());
			  if(cap <= 0) {
			 return LocalizationManager.get("validation.capacity.positive");
			  }
		}catch(NumberFormatException e){
			 return LocalizationManager.get("validation.capacity.invalid");
		}
		return null;
	}

	public String capacityUpdateValidation(int conferenceID, int newCapacity) throws SQLException{
		int confirmed = getConfirmedCount(conferenceID);
		if(newCapacity < confirmed){
			return MessageFormat.format(LocalizationManager.get("validation.capacity.minimum"), confirmed);
		}
		return null;
	}

	public String dateValidation(LocalDateTime start, LocalDateTime end){
		if(start == null || end == null){
			 return LocalizationManager.get("validation.date.empty");
		}
		if(!end.isAfter(start)){
			 return LocalizationManager.get("validation.date.invalid");
		}
		return null;
	}

	public String deleteConferenceValidation(int conferenceID) throws SQLException{
		RegistrationsDAO db = new RegistrationsDAO();
		List<Registration> registrations = db.getRegistrationsByConference(conferenceID);
		for(Registration r : registrations){
			if(r.getStatus().equals("CONFIRMED") || r.getStatus().equals("WAITLISTED")){
			 return LocalizationManager.get("validation.delete.registered");
			}
		}
		return null;
	}

	public int getConfirmedCount(int conferenceID) throws SQLException{
		RegistrationsDAO db = new RegistrationsDAO();
		List<Registration> registrations = db.getRegistrationsByConference(conferenceID);
		int confirmed = 0;
		for(Registration r : registrations){
			if(r.getStatus().equals("CONFIRMED")){
				confirmed++;
			}
		}
		return confirmed;
	}

	public int getWaitlistedCount(int conferenceID) throws SQLException{
		RegistrationsDAO db = new RegistrationsDAO();
		List<Registration> registrations = db.getRegistrationsByConference(conferenceID);
		int waitlisted = 0;
		for(Registration r : registrations){
			if(r.getStatus().equals("WAITLISTED")){
				waitlisted++;
			}
		}
		return waitlisted;
	}

	public boolean isConferenceFull(int conferenceID, int capacity) throws SQLException{
		int available = getAvailableSeats(conferenceID, capacity);
		if(available <= 0){
			return true;
		}
		return false;
	}

	public int getAvailableSeats(int conferenceID, int capacity) throws SQLException{
		int confirmed = getConfirmedCount(conferenceID);
		int available = capacity - confirmed;
		return available;
	}

	public void alertMessage(String message, Alert.AlertType type) {
		Alert alert = new Alert(type);
		alert.setTitle(LocalizationManager.get("alert.conference.title"));
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public List<User> getConfirmedParticipants(int conferenceId) throws SQLException{
		RegistrationsDAO db = new RegistrationsDAO();
		UserDAO user = new UserDAO();
		List<Registration> registrations = db.getRegistrationsByConference(conferenceId);
		List<Registration> confirmed = registrations.stream()
											.filter(r -> r.getStatus().equals("CONFIRMED"))
											.toList();
		List<User> participants = new ArrayList<>();
		for(Registration r : confirmed){
			User u = user.getUserById(r.getUserId());
			if(u != null){
				participants.add(u);
			}
		}
		return participants;
	}

	public List<User> getWaitlistedParticipants(int conferenceId) throws SQLException{
		RegistrationsDAO db = new RegistrationsDAO();
		UserDAO user = new UserDAO();
		List<Registration> registrations = db.getRegistrationsByConference(conferenceId);
		List<Registration> waitlisted = registrations.stream()
											.filter(r -> r.getStatus().equals("WAITLISTED"))
											.sorted(Comparator.comparing(Registration::getWaitlistPosition))
											.toList();
		List<User> participants = new ArrayList<>();
		for(Registration r : waitlisted){
			User u = user.getUserById(r.getUserId());

			if(u != null){
				participants.add(u);
			}
		}
		return participants;
	}

	public List<Registration> getParticipantRegistrations(int userId) throws SQLException{
		RegistrationsDAO db = new RegistrationsDAO();
		List<Registration> registrations = db.getRegistrationsByUser(userId);
		List<Registration> activeRegistrations = registrations.stream()
											.filter(r -> r.getStatus().equals("WAITLISTED") || r.getStatus().equals("CONFIRMED"))
											.toList();
		return activeRegistrations;
	}

	public List<Conference> getUnregisteredConference() throws SQLException{
		ConferencesDAO cdb = new ConferencesDAO();
		RegistrationsDAO rdb = new RegistrationsDAO();

		List<Conference> conferences = cdb.getAllConferences();
		List<Registration> registrations = rdb.getAllRegistrations();


		//we only need wether a conference has atleast one confirmed or waitlisted , dont duplicate conference ids
		Set<Integer> registeredIDS = new HashSet<>();
		for(Registration r : registrations){
			if(r.getStatus().equals("CONFIRMED") || r.getStatus().equals("WAITLISTED")){
				registeredIDS.add(r.getConferenceId());
			}
		}

		List<Conference> unregistered = new ArrayList<>();
		for(Conference c : conferences){
			if(!registeredIDS.contains(c.getConferenceID())){
				unregistered.add(c);
			}
		}
		return unregistered;
	}

	public void promoteWaitlistedParticipants(int conferenceID) throws SQLException{
		ConferencesDAO cdb = new ConferencesDAO();
		RegistrationsDAO rdb = new RegistrationsDAO();
		Conference conference = cdb.getConferenceByID(conferenceID);
		int available = getAvailableSeats(conferenceID, conference.getCapacity());

		//create the waitlist queue
		List<Registration> registrations = rdb.getRegistrationsByConference(conferenceID);
		Queue<Registration> waitlist = new ArrayDeque<>();
		registrations.stream()
					.filter(r -> r.getStatus().equals("WAITLISTED"))
					.sorted(Comparator.comparing(Registration::getWaitlistPosition))
					.forEach(waitlist::offer);

		
		while(available > 0 && !waitlist.isEmpty()){
			Registration r = waitlist.poll();
			if(hasSchedulingConflict(r.getUserId(), conference)){
				continue;
			}
			r.setStatus("CONFIRMED");
			r.setWaitlistPosition(null);
			if(rdb.updateRegistration(r)){
				available--;
			}

		}

		List<Registration> remaining = rdb.getRegistrationsByConference(conferenceID)
										.stream()
										.filter(r -> r.getStatus().equals("WAITLISTED"))
										.sorted(Comparator.comparing(Registration::getWaitlistPosition))
										.toList();

		int position = 1;
		for(Registration r : remaining){
			r.setWaitlistPosition(position);
			rdb.updateRegistration(r);
			position++;
		}

	}

	public boolean hasSchedulingConflict(int userID, Conference conference) throws SQLException{
		RegistrationsDAO rdb = new RegistrationsDAO();
		ConferencesDAO cdb = new ConferencesDAO();

		List<Registration> registrations = rdb.getRegistrationsByUser(userID);

		for(Registration r : registrations){
			if(r.getStatus().equals("CONFIRMED") && r.getConferenceId() != conference.getConferenceID()){

				Conference other = cdb.getConferenceByID(r.getConferenceId());

				if(conference.getStartDateTime().isBefore(other.getEndDateTime()) &&
				conference.getEndDateTime().isAfter(other.getStartDateTime())){
					return true;
				}
			}
		}
		return false;
}



}

