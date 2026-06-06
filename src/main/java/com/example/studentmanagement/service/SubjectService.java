package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Subject;
import com.example.studentmanagement.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {
    private final SubjectRepository repository;

    public List<Subject> getAll() { return repository.findAll(); }
    public Subject getById(Long id) { return repository.findById(id).orElse(null); }
    public void save(Subject subject) { repository.save(subject); }
    public void delete(Long id) { repository.deleteById(id); }
}
