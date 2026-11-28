package com.college.studentmark.service;

import com.college.studentmark.dto.StudentMarkDTO;

import java.util.List;

/**
 * Service interface for StudentMark operations (S7).
 * Defines the contract for the business logic layer.
 * Method names match the spec operations for easy traceability.
 */
public interface MarkService {

    /** S8: MarkAdd — create a new student mark record. */
    StudentMarkDTO markAdd(StudentMarkDTO dto);

    /** S8: MarkDisplay — list all student mark records. */
    List<StudentMarkDTO> markDisplay();

    /** S8: MarkGetById — retrieve a single record by its ID. */
    StudentMarkDTO markGetById(Integer studentId);

    /** S8: MarkUpdate — update an existing record. Path ID wins over body ID. */
    StudentMarkDTO markUpdate(Integer studentId, StudentMarkDTO dto);

    /** S8: MarkDelete — delete a record by ID. */
    void markDelete(Integer studentId);

    /** S8: Rep: Threshold — find marks >= minMarks. */
    List<StudentMarkDTO> reportThreshold(Integer minMarks);

    /** S8: Rep: Subject — find marks by subject (case-insensitive). */
    List<StudentMarkDTO> reportSubject(String subject);

    /** S8: Rep: TopScorers — find top N scorers using Pageable. */
    List<StudentMarkDTO> reportTopScorers(Integer limit);
}
