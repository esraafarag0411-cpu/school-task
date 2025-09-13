package com.example.school;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@CrossOrigin
public class CourseController {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping
    public Course addCourse(@RequestBody Course courseDetails) {
        Student student = studentRepository.findById(courseDetails.getStudent().getId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Course course = new Course();
        course.setCourseName(courseDetails.getCourseName());
        course.setGrade(courseDetails.getGrade());
        course.setStudent(student);

        return courseRepository.save(course);
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
}
