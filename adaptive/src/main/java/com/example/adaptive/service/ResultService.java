package com.example.adaptive.service;

import com.example.adaptive.entity.Result;
import com.example.adaptive.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    public void saveResult(Result result) {
        resultRepository.save(result);
    }

    public List<Result> getResultsByStudentName(String studentName) {
        return resultRepository.findByStudentName(studentName);
    }
}