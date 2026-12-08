package be.sos.service;

import be.sos.model.Course;
import be.sos.repository.CourseRepository;

import java.util.List;
import java.util.Optional;

public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> getAllCourse() {
        return courseRepository.findAll();
    }

    public Optional<Course> getCourseById(Integer id) {
        return courseRepository.findById(id);
    }

    public Course addCourse(Course newCourse) {
        return courseRepository.add(newCourse);
    }

    public Course addCourseWithId(Course newCourse) {
        return courseRepository.addWithId(newCourse);
    }

    public Course updateCourse(Course course) {
        return courseRepository.update(course);
    }

    public void deleteCourse(Course course) {
        courseRepository.delete(course.getId());
    }

    public void clearAllCourses() {
        courseRepository.clearAll();
    }
    
    public String getHeaderFile() {
        return courseRepository.getHeaderFile();
    }
}
