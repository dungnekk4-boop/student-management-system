package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository repository;

    public Page<Student> getAll(Pageable pageable){
        return repository.findAll(pageable);
    }
    
    public Page<Student> search(String keyword, Pageable pageable){
        return repository.findByFullNameContainingIgnoreCase(keyword, pageable);
    }

    public Student getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Optional<Student> findByStudentCode(String studentCode) {
        return repository.findByStudentCode(studentCode);
    }

    public Optional<Student> findByUserUsername(String username) {
        return repository.findByUserUsername(username);
    }

    public Student save(Student student){
        return repository.save(student);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void unassignClass(Long clazzId) {
        List<Student> students = repository.findByClazzId(clazzId);
        students.forEach(student -> student.setClazz(null));
        repository.saveAll(students);
    }

    @Transactional
    public void removeSubject(Long subjectId) {
        List<Student> students = repository.findBySubjects_Id(subjectId);
        students.forEach(student -> {
            if (student.getSubjects() != null) {
                student.getSubjects().removeIf(subject -> subject.getId().equals(subjectId));
            }
        });
        repository.saveAll(students);
    }
}
