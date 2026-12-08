package be.sos.repository;

import be.sos.model.Course;
import be.sos.parser.CourseParser;
import be.sos.utils.CommonData;

import java.nio.file.Path;

public class CourseFileRepository
        extends AbstractFileRepository<Course, Integer>
        implements CourseRepository {

    private static final String HEADER = "id;title";

    private static final CourseParser parser = new CourseParser();

    public CourseFileRepository(Path path) {
        super(path, HEADER, parser,0);
    }

    @Override
    protected Integer incrementId(Integer id) {
        return id + 1;
    }

    @Override
    protected String getRepositoryName() {
        return "Course";
    }

    // getAll(), find(), add(), delete() already define in super class

    @Override
    public Course update(Course elt) {

        if (elt.getId() == null) {
            throw new NullPointerException("Update Course error : id cannot be null");
        }

        Course courseToUpdate = findById(elt.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Course with id " + elt.getId() + " not found"));

        if (elements.stream().anyMatch(c ->
                !c.getId().equals(elt.getId()) && c.equals(elt))) {
            throw new IllegalArgumentException(
                    "Course title " + elt.getTitle() + " already exists");
        }

        // Mise à jour des propriétés
        courseToUpdate.setTitle(elt.getTitle());

        writeAllFile();
        return courseToUpdate;
    }

}