package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Clazz;
import com.example.studentmanagement.repository.ClazzRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClazzService {
    private final ClazzRepository repository;

    public List<Clazz> getAll() { return repository.findAll(); }
    public Clazz getById(Long id) { return repository.findById(id).orElse(null); }
    public void save(Clazz clazz) { repository.save(clazz); }
    public void delete(Long id) { repository.deleteById(id); }
}
