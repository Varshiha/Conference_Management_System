package com.conferences.tests;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import com.conferences.service.ConferenceServices;
import com.conferences.model.LocalizationManager;
import com.conferences.model.Registration;

import java.util.List;
import com.conferences.model.Conference;
import java.sql.SQLException;
import java.time.LocalDateTime;
import com.conferences.model.User;

public class ConferenceServicesTest {

    private ConferenceServices services;

    @BeforeEach 
    public void setUp(){
        services = new ConferenceServices();
    }

    @Test 
    public void testInvalidTitle(){
        String result = services.titleValidation("");
        assertEquals(LocalizationManager.get("validation.title.invalid"), result);
    }

    @Test 
    public void testValidTitle(){
        String result = services.titleValidation("Technology COnference");
        assertNull(result);
    }

    @Test 
    public void testEmptyCapacity(){
        String result = services.capacityValidation("");
        assertEquals(LocalizationManager.get("validation.capacity.empty"), result);
    }

    @Test 
    public void testNegativeCapacity(){
        String result = services.capacityValidation("-10");
        assertEquals(LocalizationManager.get("validation.capacity.positive"), result);
    }
    @Test 
    public void testInvalidCapacity(){
        String result = services.capacityValidation("abc");
        assertEquals(LocalizationManager.get("validation.capacity.invalid"), result);
    }
    @Test 
    public void testValidCapacity(){
        String result = services.capacityValidation("50");
        assertNull(result);

    }
    @Test 
    public void testEqualsDates(){
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 14, 0);
        LocalDateTime end = start;
        String result = services.dateValidation(start, end);
        assertEquals(LocalizationManager.get("validation.date.invalid"), result);
    }

    @Test 
    public void testValidDates(){
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 14, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 16, 0);
        String result = services.dateValidation(start, end);
        assertNull(result);
    }

    @Test 
    public void testCapacityUpdateValidation() throws SQLException{
        int conferenceID = 5;
        int confirmed = services.getConfirmedCount(conferenceID);
        assertTrue(confirmed > 0);
        String result = services.capacityUpdateValidation(conferenceID, confirmed-1);
        assertNotNull(result);
    }
    @Test 
    public void testDeleteConferenceValidation() throws SQLException{
        int conferenceID= 5;
        String result = services.deleteConferenceValidation(conferenceID);
        assertEquals(LocalizationManager.get("validation.delete.registered"), result);
    }

    @Test 
    public void testAvailableSeats() throws SQLException{
        int conferenceID= 5;
        int capacity = 50;
        int confirmed = services.getConfirmedCount(conferenceID);
        int result = services.getAvailableSeats(conferenceID, capacity);
        assertEquals(capacity - confirmed, result);
    }

    @Test 
    public void testConferenceFull() throws SQLException{
        int conferenceID = 5;
        int confirmed = services.getConfirmedCount(conferenceID);
        assertTrue(confirmed > 0);
        boolean result = services.isConferenceFull(conferenceID, confirmed);
        assertTrue(result);
    }
    @Test 
    public void testConferenceNotFull() throws SQLException{
        int conferenceID = 5;
        int confirmed = services.getConfirmedCount(conferenceID);
        boolean result = services.isConferenceFull(conferenceID, confirmed+5);
        assertFalse(result);
    }

    @Test 
    public void testUnregisteredConferences() throws SQLException{
        List<Conference> conferences = services.getUnregisteredConference();
        assertFalse(conferences.isEmpty());
        for(Conference c : conferences){
            int id = c.getConferenceID();
            assertEquals(0, services.getConfirmedCount(id));
            assertEquals(0, services.getWaitlistedCount(id));

        }
    }

    @Test 
    public void testInvalidDates(){
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 14, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);
        String result = services.dateValidation(start, end);
        assertEquals(LocalizationManager.get("validation.date.invalid"), result);
    }

    @Test 
    public void tetsCOnfirmationParticipants() throws SQLException{
        List<User> participants = services.getConfirmedParticipants(5);
        assertEquals(2, participants.size());
    }

    @Test
public void testConfirmedParticipants() throws SQLException{
    List<User> participants = services.getConfirmedParticipants(5);
    assertEquals(2, participants.size());
    assertTrue(participants.stream().anyMatch(u -> u.getId() == 1));
    assertTrue(participants.stream().anyMatch(u -> u.getId() == 3));
}
@Test
public void testWaitlistedParticipants() throws SQLException{
    List<User> participants = services.getWaitlistedParticipants(5);
    assertEquals(2, participants.size());
    assertEquals(2, participants.get(0).getId());
}

@Test
public void testParticipantRegistrations() throws SQLException{
    List<Registration> registrations = services.getParticipantRegistrations(2);
    assertFalse(registrations.isEmpty());
    for(Registration r : registrations){
        assertEquals(2, r.getUserId());
        assertTrue(r.getStatus().equals("CONFIRMED") || r.getStatus().equals("WAITLISTED"));
    }
}

@Test
public void testConfirmedCount() throws SQLException{
    int result = services.getConfirmedCount(5);
    assertEquals(2, result);
}

@Test
public void testWaitlistedCount() throws SQLException{
    int result = services.getWaitlistedCount(5);
    assertEquals(2, result);
}

@Test
public void testAllowedConferenceDeletion() throws SQLException{
    String result = services.deleteConferenceValidation(2);
    assertNull(result);
}
    
}
