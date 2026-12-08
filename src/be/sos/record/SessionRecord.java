package be.sos.record;

import be.sos.repository.Identifiable;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class SessionRecord implements Identifiable<Long> {
    private Long id;
    private Integer courseId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private Integer instructorId;
    private List<Integer> studentsId;

    public SessionRecord(Long id, Integer courseId, LocalDate startDate, LocalDate endDate, String location, Integer instructorId, List<Integer> studentsId) {

        if(courseId == null) throw new NullPointerException("courseId cannot be null");
        if(startDate == null) throw new NullPointerException("startDate cannot be null");
        if(endDate == null) throw new NullPointerException("endDate cannot be null");

        this.id = id;
        this.courseId = courseId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.location = location;
        this.instructorId = instructorId;
        this.studentsId = studentsId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location.replace(";", " ");
    }

    public Integer getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(Integer instructorId) {
        this.instructorId = instructorId;
    }

    public List<Integer> getStudentsId() {
        return studentsId;
    }

    public void setStudentsId(List<Integer> studentsId) {
        this.studentsId = studentsId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionRecord session)) return false;
        return Objects.equals(courseId, session.courseId) && Objects.equals(startDate, session.startDate) && Objects.equals(endDate, session.endDate) && Objects.equals(location, session.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId, startDate, endDate, location);
    }

    @Override
    public String toString() {
        return "Session{" +
                "id=" + id +
                ", courseId=" + courseId +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", location='" + location + '\'' +
                ", instructorId=" + instructorId +
                ", studentsId=" + studentsId +
                '}';
    }
}
