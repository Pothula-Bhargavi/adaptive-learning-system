package com.example.adaptive.repository;

import com.example.adaptive.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudentName(String studentName);
}