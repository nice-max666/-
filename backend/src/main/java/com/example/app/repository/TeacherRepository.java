package com.example.app.repository;

import com.example.app.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, String> {
    Optional<Teacher> findByTeacherIdAndPassword(String teacherId, String password);
    Optional<Teacher> findByTeacherId(String teacherId);
}