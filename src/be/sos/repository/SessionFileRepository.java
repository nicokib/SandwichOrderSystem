package be.sos.repository;

import be.sos.model.Session;
import be.sos.parser.SessionRecordParser;
import be.sos.record.SessionRecord;
import be.sos.utils.CommonData;

import java.nio.file.Path;

public class SessionFileRepository
        extends AbstractFileRepository<SessionRecord, Long>
        implements SessionRepository {

    private static final String FILENAME = CommonData.getPathData() +"/sessions.csv";
    private static final String HEADER = "id;courseId;startDate;endDate;location;instructorId;studentsId";

    private static final SessionRecordParser parser = new SessionRecordParser();

    public SessionFileRepository(Path path) {
        super(path, HEADER, parser,0L);
    }

    @Override
    protected Long incrementId(Long id) {
        return id + 1;
    }

    @Override
    protected String getRepositoryName() {
        return "Session";
    }

    // getAll(), find(), add(), delete() already define in super class

    @Override
    public SessionRecord update(SessionRecord elt) {

        if (elt.getId() == null) {
            throw new NullPointerException("Update Session error : id cannot be null");
        }

        SessionRecord sessionToUpdate = findById(elt.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Session with id " + elt.getId() + " not found"));

        if (elements.stream().anyMatch(c ->
                !c.getId().equals(elt.getId()) && c.equals(elt))) {
            throw new IllegalArgumentException(
                    "This session already exists");
        }

        // Mise à jour des propriétés
        sessionToUpdate.setCourseId(elt.getCourseId());
        sessionToUpdate.setStartDate(elt.getStartDate());
        sessionToUpdate.setEndDate(elt.getEndDate());
        sessionToUpdate.setLocation(elt.getLocation());
        sessionToUpdate.setInstructorId(elt.getInstructorId());
        sessionToUpdate.setStudentsId(elt.getStudentsId());
        writeAllFile();

        return sessionToUpdate;
    }

}