package com.conferences.tests;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import com.conferences.service.RegistrationsServices;
import com.conferences.DAO.RegistrationsDAO;
import com.conferences.DAO.ConferencesDAO;
import com.conferences.model.Registration;
import com.conferences.model.Conference;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class RegistrationsServicesTest {

    private RegistrationsServices service = new RegistrationsServices();
    private RegistrationsDAO rdb = new RegistrationsDAO();
    private ConferencesDAO cdb = new ConferencesDAO();
    

    private Conference conference;
    private int userID = 8;

    @BeforeEach
    public void setUp() throws SQLException {
        conference = new Conference("Registration Test Conference",2,LocalDateTime.of(2030, 1, 1, 10, 0),LocalDateTime.of(2030, 1, 1, 12, 0),"Vanier College");
        cdb.addConference(conference);
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        List<Registration> registrations =rdb.getRegistrationsByConference(conference.getConferenceID());
        for(Registration r : registrations){
            rdb.deleteRegistration(r.getRegistrationId());
        }
        cdb.deleteConference(conference.getConferenceID());
    }

    @Test 
    public void testIsAlreadyRegistered() throws SQLException{
        Registration registration = new Registration(conference.getConferenceID(), userID, LocalDateTime.now(), "CONFIRMED", null);
        rdb.addRegistration(registration);
        assertTrue(service.isAlreadyRegistered(userID, conference.getConferenceID()));
    }

    @Test
    public void testGetNextWaitlistPosition() throws SQLException {
        Registration registration = new Registration(conference.getConferenceID(),userID,LocalDateTime.now(),"WAITLISTED",1);
        rdb.addRegistration(registration);
        assertEquals(2, service.getNextWaitlistPosition(conference.getConferenceID()));
    }

    @Test
    public void testRegisterParticipant() throws SQLException {
        String result = service.registerParticipant(userID, conference.getConferenceID());
        assertEquals("CONFIRMED", result);
        assertTrue(service.isAlreadyRegistered(userID, conference.getConferenceID()));
    }

    @Test
    public void testRegisterWaitlisted() throws SQLException {
        service.registerParticipant(5, conference.getConferenceID());
        service.registerParticipant(6, conference.getConferenceID());
        String result = service.registerParticipant(userID, conference.getConferenceID());
        assertEquals("WAITLISTED", result);
        assertTrue(service.isAlreadyRegistered(userID, conference.getConferenceID()));
    }

    @Test
    public void testCancelRegistration() throws SQLException {
        service.registerParticipant(userID, conference.getConferenceID());
        String result = service.cancelRegistration(userID, conference.getConferenceID());
        assertEquals("CANCELLED", result);
        assertFalse(service.isAlreadyRegistered(userID, conference.getConferenceID()));
    }


}