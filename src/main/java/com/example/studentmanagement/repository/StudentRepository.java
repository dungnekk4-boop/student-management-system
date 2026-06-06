package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findByFullNameContainingIgnoreCase(String keyword, Pageable pageable);
    Optional<Student> findByStudentCode(String studentCode);
    Optional<Student> findByUserUsername(String username);
    List<Student> findByClazzId(Long clazzId);
    List<Student> findBySubjects_Id(Long subjectId);
}
