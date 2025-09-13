package com.example.school;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    // Add or save a new student
    @PostMapping
    public Student saveStudent(@RequestBody Student student) {
        calculateAverage(student);
        return studentRepository.save(student);
    }

    // Update existing student
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student updatedStudent) {
        return studentRepository.findById(id).map(student -> {
            student.setName(updatedStudent.getName());
            student.setAge(updatedStudent.getAge());

            if (updatedStudent.getCourses() != null && !updatedStudent.getCourses().isEmpty()) {
                updatedStudent.getCourses().forEach(c -> c.setStudent(student));
                student.setCourses(updatedStudent.getCourses());
            }

            calculateAverage(student);
            return studentRepository.save(student);
        }).orElseThrow(() -> new RuntimeException("Student not found"));
    }

    // Get all students sorted by percentage descending
    @GetMapping
    public List<Student> getStudents() {
        List<Student> students = studentRepository.findAll();
        students.sort(Comparator.comparing(
                Student::getPercentage,
                Comparator.nullsLast(Double::compareTo)
        ).reversed());
        return students;
    }

    // Delete student by ID
    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentRepository.deleteById(id);
    }

    // Method to calculate average and percentage for a student
    private void calculateAverage(Student student) {
        Double avg = 0.0;
        if (student.getCourses() != null && !student.getCourses().isEmpty()) {
            avg = student.getCourses().stream()
                    .mapToDouble(c -> c.getGrade() != null ? c.getGrade() : 0.0)
                    .average()
                    .orElse(0.0);
        }
        student.setAverage(avg);
        student.setPercentage(avg);
    }
}
