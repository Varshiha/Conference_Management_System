/**
 * Provides JUnit tests to verify conference
 * database operations.
 */
package com.conferences.tests;
import com.conferences.DAO.ConferencesDAO;
import com.conferences.model.Conference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDateTime;
import java.sql.SQLException;
import java.util.List;

public class ConferencesDAOTest {
    private ConferencesDAO cd = new ConferencesDAO();
    private Conference c;
   
    @Test
    public void testAddConference() throws SQLException {
        c = new Conference("Test Conference", 15, LocalDateTime.of(2026, 12, 2, 9, 0), LocalDateTime.of(2026, 12, 2, 12, 0), "Laval");
        boolean result = cd.addConference(c);
        assertEquals(true, result);

    }

    @Test 
    public void testDeleteConference() throws SQLException{
        c = new Conference("Test Conference", 2, LocalDateTime.of(2026, 12, 6, 1, 0), LocalDateTime.of(2026, 12, 6, 3, 0), "Montreal");
        cd.addConference(c);
        boolean result = cd.deleteConference(c.getConferenceID());
        assertEquals(true, result);
        assertEquals(null, cd.getConferenceByID(c.getConferenceID()));
    }

    @Test 
    public void testGetConferenceByID() throws SQLException{
        c = new Conference("Test Conference", 4, LocalDateTime.of(2026, 12, 6, 1, 0), LocalDateTime.of(2026, 12, 6, 3, 0), "Montreal");
        cd.addConference(c);
        Conference result = cd.getConferenceByID((c.getConferenceID()));
        assertEquals("Test Conference", result.getTitle());
    }

    @Test 
    public void testGetAllConferences() throws SQLException{
        List<Conference> conferences = cd.getAllConferences();
        assertEquals(false, conferences.isEmpty());
    }
    @Test 
    public void testUpdateConference() throws SQLException{
        c = new Conference("Test Conference", 20, LocalDateTime.of(2026, 12, 6, 1, 0), LocalDateTime.of(2026, 12, 6, 3, 0), "Montreal");
        cd.addConference(c);
        c.setTitle("Test Conference Update");
        boolean result = cd.updateConference(c);
        Conference c1 = cd.getConferenceByID((c.getConferenceID()));
        assertEquals(true, result);
        assertEquals("Test Conference Update", c1.getTitle());

    }
    @AfterEach 
    public void cleanUp() throws SQLException{
        if(c != null && c.getConferenceID() > 0){
            if(cd.getConferenceByID(c.getConferenceID()) != null){
                 cd.deleteConference(c.getConferenceID());
            }
        }
    }
}
