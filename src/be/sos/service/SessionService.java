package be.sos.service;

import be.sos.mapper.SandwichMapper;
import be.sos.mapper.SessionMapper;
import be.sos.model.Course;
import be.sos.model.Person;
import be.sos.model.Sandwich;
import be.sos.model.Session;
import be.sos.record.SandwichRecord;
import be.sos.record.SessionRecord;
import be.sos.repository.CourseRepository;
import be.sos.repository.PersonRepository;
import be.sos.repository.SessionRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SessionService {
    private final SessionRepository sessionRepository;
    private final CourseRepository courseRepository;
    private final PersonRepository personRepository;
    private final SessionMapper sessionMapper = new SessionMapper();


    public SessionService(SessionRepository sessionRepository,
                          CourseRepository courseRepository,
                          PersonRepository personRepository) {
        this.sessionRepository = sessionRepository;
        this.courseRepository = courseRepository;
        this.personRepository = personRepository;
    }

    public List<Session> getAllSessions() {
        return sessionRepository.findAll().stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());
    }

    public Optional<Session> getSessionById(Long id) {
        return sessionRepository.findById(id)
                .map(this::convertToModel);
    }

    public Session addSession(Session newSession) {
        SessionRecord recordToSave = sessionMapper.toRecord(newSession);
        SessionRecord savedRecord = sessionRepository.add(recordToSave);
        return convertToModel(savedRecord);
    }

    public Session addSessionWithId(Session newSession) {
        SessionRecord recordToSave = sessionMapper.toRecord(newSession);
        SessionRecord savedRecord = sessionRepository.addWithId(recordToSave);
        return convertToModel(savedRecord);
    }

    public Session updateSession(Session session) {
        SessionRecord recordToUpdate = sessionMapper.toRecord(session);
        SessionRecord updatedRecord = sessionRepository.update(recordToUpdate);

        return convertToModel(updatedRecord);
    }

    public void deleteSession(Session session) {
        SessionRecord recordToUpdate = sessionMapper.toRecord(session);
        sessionRepository.delete(recordToUpdate.getId());
    }

    public void clearAllSessions() {
        sessionRepository.clearAll();
    }

    public List<Session> getSessionOfAnUser(Person user, LocalDate date) {
        if (user == null || date == null) {
            return Collections.emptyList();
        }

        return sessionRepository.findAll().stream()
                .filter(record -> (!date.isBefore(record.getStartDate())) && (!date.isAfter(record.getEndDate())))
                .map(this::convertToModel)
                .filter(s -> user.equals(s.getInstructor())
                        || (s.getStudents() != null && s.getStudents().contains(user)))
                .collect(Collectors.toList());
    }

    private Session convertToModel(SessionRecord record) {
        Course course = courseRepository.findById(record.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Course introuvable pour l'ID : " + record.getCourseId()));

        Person instructor = null;
        if (record.getInstructorId() != null) {
            instructor = personRepository.findById(record.getInstructorId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Instructeur introuvable pour l'ID : " + record.getInstructorId()));
        }

        List<Person> students = Collections.emptyList();
        if (record.getStudentsId() != null && !record.getStudentsId().isEmpty()) {
            students = record.getStudentsId().stream()
                    .map(studentId -> personRepository.findById(studentId)
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Étudiant introuvable pour l'ID : " + studentId)))
                    .collect(Collectors.toList());
        }

        return sessionMapper.toModel(record, course, instructor, students);
    }

    public String getHeaderFile() {
        return sessionRepository.getHeaderFile();
    }
}