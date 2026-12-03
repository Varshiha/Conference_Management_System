/**
 * Provides JUnit tests to verify registration
 * database operations.
 *
 */
package com.conferences.tests;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import com.conferences.DAO.RegistrationsDAO;
import com.conferences.model.Registration;

public class RegistrationsDAOTest {
    private RegistrationsDAO rd = new RegistrationsDAO();
    private Registration r;
    @Test 
    public void testAddRegistrations() throws SQLException{
        r = new Registration(6, 2,  LocalDateTime.of(2026, 11, 5, 9, 0), "CONFIRMED", null);
        boolean result = rd.addRegistration(r);
        assertEquals(true, result);
    }

    @Test 
    public void testdeleteRegistrations() throws SQLException{
        r = new Registration(6, 2,  LocalDateTime.of(2026, 11, 5, 9, 0), "CONFIRMED", null);
        rd.addRegistration(r);
        boolean result = rd.deleteRegistration(r.getRegistrationId());
        assertEquals(true, result);
    }

    @Test 
    public void testGetRegistrationById() throws SQLException{
        r = new Registration(6, 2,  LocalDateTime.of(2026, 11, 5, 16, 0), "CONFIRMED", null);
        rd.addRegistration(r);
        Registration r1 = rd.getRegistrationById(r.getRegistrationId());
        assertEquals("CONFIRMED", r1.getStatus());
    }

    @Test 
    public void testGetRegistrationsByUser() throws SQLException{
        int before = rd.getRegistrationsByUser(2).size();
        r = new Registration(6, 2,  LocalDateTime.of(2026, 11, 5, 16, 0), "CONFIRMED", null);
        rd.addRegistration(r);
        List<Registration> usersReg = rd.getRegistrationsByUser(r.getUserId());
        assertEquals(before+1, usersReg.size());
    }

    @Test 
    public void testGetRegistrationsByConference() throws SQLException{
        int before = rd.getRegistrationsByConference(4).size();
        r = new Registration(4, 5,  LocalDateTime.of(2026, 11, 5, 16, 0), "CONFIRMED", null);
        rd.addRegistration(r);
        List<Registration> conferencesReg = rd.getRegistrationsByConference(r.getConferenceId());
        assertEquals(before+1, conferencesReg.size());
    }

    @Test 
    public void testUpdateRegistration() throws SQLException{
        r = new Registration(6,2,  LocalDateTime.of(2026, 11, 5, 16, 0), "CONFIRMED", null);
        rd.addRegistration(r);
        r.setStatus("CANCELLED");
        rd.updateRegistration(r);
        Registration testReg = rd.getRegistrationById(r.getRegistrationId());
        assertEquals("CANCELLED", testReg.getStatus());
    }

    @AfterEach 
    public void cleanUp() throws SQLException{
        if( r != null && r.getRegistrationId() > 0){
            if(rd.getRegistrationById(r.getRegistrationId()) != null){
                rd.deleteRegistration(r.getRegistrationId());
            }
        }
    }
}
