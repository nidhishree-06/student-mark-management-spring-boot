-- Schema for Student Mark Management System (S1)
-- Creates the database and StudentMarks table with the exact column definitions from the spec.

CREATE DATABASE IF NOT EXISTS student_marks_db;
USE student_marks_db;

CREATE TABLE IF NOT EXISTS StudentMarks (
    StudentID   INT PRIMARY KEY AUTO_INCREMENT,
    StudentName VARCHAR(100) NOT NULL,
    Subject     VARCHAR(50)  NOT NULL,
    Marks       INT          NOT NULL,
    ExamDate    DATE         NOT NULL
);
