package com.college.studentmark.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * JPA entity mapping to the StudentMarks table (S1, S2).
 * Column names match the spec exactly: StudentID, StudentName, Subject, Marks, ExamDate.
 * The PhysicalNamingStrategyStandardImpl in application.properties ensures
 * Hibernate uses these names as-is instead of converting to snake_case.
 */
@Entity
@Table(name = "StudentMarks")
public class StudentMark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "StudentID")
    private Integer studentId;

    @NotBlank(message = "Student name is required")
    @Size(max = 100, message = "Student name must not exceed 100 characters")
    @Column(name = "StudentName", nullable = false, length = 100)
    private String studentName;

    @NotBlank(message = "Subject is required")
    @Size(max = 50, message = "Subject must not exceed 50 characters")
    @Column(name = "Subject", nullable = false, length = 50)
    private String subject;

    @NotNull(message = "Marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Column(name = "Marks", nullable = false)
    private Integer marks;

    @NotNull(message = "Exam date is required")
    @Column(name = "ExamDate", nullable = false)
    private LocalDate examDate;

    // Default constructor required by JPA
    public StudentMark() {
    }

    // All-args constructor for convenience (used by DataSeeder and tests)
    public StudentMark(String studentName, String subject, Integer marks, LocalDate examDate) {
        this.studentName = studentName;
        this.subject = subject;
        this.marks = marks;
        this.examDate = examDate;
    }

    // Getters and setters

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getMarks() {
        return marks;
    }

    public void setMarks(Integer marks) {
        this.marks = marks;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }
}
