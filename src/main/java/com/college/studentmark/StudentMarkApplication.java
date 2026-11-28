package com.college.studentmark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Student Mark Management System.
 * Spring Boot auto-configures JPA, Web, Validation and Actuator
 * based on the starters declared in pom.xml.
 */
@SpringBootApplication
public class StudentMarkApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentMarkApplication.class, args);
    }
}
