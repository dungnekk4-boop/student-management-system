package com.example.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name="classes")
@Getter
@Setter
public class Clazz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, columnDefinition = "nvarchar(255)")
    private String classCode;

    @Column(nullable = false, columnDefinition = "nvarchar(255)")
    private String className;

    private Integer capacity;

    @OneToMany(mappedBy = "clazz")
    private List<Student> students;

    public int getRegisteredCount() {
        return students == null ? 0 : students.size();
    }

    public boolean hasAvailableSeat() {
        return capacity == null || capacity <= 0 || getRegisteredCount() < capacity;
    }
}
