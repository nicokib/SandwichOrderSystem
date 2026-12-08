package be.sos.mapper;

import be.sos.model.Course;
import be.sos.model.Person;
import be.sos.model.Session;
import be.sos.record.SessionRecord;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class SessionMapper {

    /**
     * Convertit un modèle Session en SessionRecord (pour la persistance / le stockage).
     */
    public SessionRecord toRecord(Session session) {
        if (session == null) {
            return null;
        }

        Integer courseId = (session.getCourse() != null) ? session.getCourse().getId() : null;
        Integer instructorId = (session.getInstructor() != null) ? session.getInstructor().getId() : null;

        List<Integer> studentsId = (session.getStudents() != null)
                ? session.getStudents().stream()
                .filter(Objects::nonNull)
                .map(Person::getId)
                .toList()
                : Collections.emptyList();

        return new SessionRecord(
                session.getId(),
                courseId,
                session.getStartDate(),
                session.getEndDate(),
                session.getLocation(),
                instructorId,
                studentsId
        );
    }

    /**
     * Convertit un SessionRecord en modèle Session en lui fournissant les objets résolus
     * (généralement récupérés depuis leurs Repositories respectifs).
     */
    public Session toModel(SessionRecord record, Course course, Person instructor, List<Person> students) {
        if (record == null) {
            return null;
        }

        return new Session(
                record.getId(),
                course,
                record.getStartDate(),
                record.getEndDate(),
                record.getLocation(),
                instructor,
                students != null ? students : Collections.emptyList()
        );
    }
}