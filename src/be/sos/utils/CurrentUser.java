package be.sos.utils;

import be.sos.model.Person;
import be.sos.model.Session;
import be.sos.service.SessionService;

import java.time.LocalDate;
import java.util.List;


// Can be called everywhere in the Java program (to avoid in the model class)
public class CurrentUser {
    private static Person user;
    private static Session currentSession;
    private static List<Session> activeSessions;

    private final SessionService sessionService;

    public CurrentUser(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    public Person getUser() {
        return user;
    }

    public void setUser(Person newUser) {
        user = newUser;
    }

    public List<Session> getActiveSessions() {
        return activeSessions;
    }

    public void initCurrentSession() {
        activeSessions = sessionService.getSessionOfAnUser(user, LocalDate.now());
    }
}
