package com.placementiq.repository;

import com.placementiq.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findFirstByNameIgnoreCase(String name);
}
