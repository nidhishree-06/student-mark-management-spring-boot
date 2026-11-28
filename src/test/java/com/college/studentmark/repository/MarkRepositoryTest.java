package com.college.studentmark.repository;

import com.college.studentmark.entity.StudentMark;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Repository tests using @DataJpaTest (H2 in-memory database).
 * Tests the three custom query methods from S4.
 */
@DataJpaTest
@ActiveProfiles("test")
class MarkRepositoryTest {

    @Autowired
    private MarkRepository markRepository;

    @BeforeEach
    void setUp() {
        markRepository.deleteAll();

        // Insert test data with a range of marks
        markRepository.save(new StudentMark("Alice", "Mathematics", 85, LocalDate.of(2026, 3, 15)));
        markRepository.save(new StudentMark("Bob", "Physics", 60, LocalDate.of(2026, 4, 10)));
        markRepository.save(new StudentMark("Charlie", "Mathematics", 45, LocalDate.of(2026, 3, 15)));
        markRepository.save(new StudentMark("Diana", "Chemistry", 92, LocalDate.of(2026, 5, 20)));
        markRepository.save(new StudentMark("Eve", "physics", 30, LocalDate.of(2026, 4, 10))); // lowercase subject for case test
    }

    @Test
    @DisplayName("findByMarksGreaterThanEqual: boundary — equal value is included")
    void findByMarksGreaterThanEqual_boundary() {
        // 60 is the boundary: Bob has exactly 60
        List<StudentMark> results = markRepository.findByMarksGreaterThanEqual(60);

        // Should include Alice (85), Bob (60), Diana (92) — 3 records
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(m -> m.getMarks() >= 60));

        // Verify the boundary case: Bob with exactly 60 is included
        assertTrue(results.stream().anyMatch(m -> m.getMarks() == 60));
    }

    @Test
    @DisplayName("findByMarksGreaterThanEqual: returns empty when threshold is too high")
    void findByMarksGreaterThanEqual_highThreshold() {
        List<StudentMark> results = markRepository.findByMarksGreaterThanEqual(100);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("findBySubjectIgnoreCase: mixed case matches")
    void findBySubjectIgnoreCase_mixedCase() {
        // Search for "PHYSICS" should match both "Physics" and "physics"
        List<StudentMark> results = markRepository.findBySubjectIgnoreCase("PHYSICS");

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(m -> m.getSubject().equalsIgnoreCase("Physics")));
    }

    @Test
    @DisplayName("findBySubjectIgnoreCase: returns empty for non-existent subject")
    void findBySubjectIgnoreCase_noMatch() {
        List<StudentMark> results = markRepository.findBySubjectIgnoreCase("Biology");
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("findTopNByOrderByMarksDesc: returns exactly 3 rows in descending order")
    void findTopNByOrderByMarksDesc_returnsTopThree() {
        // Request top 3 using PageRequest.of(0, 3)
        List<StudentMark> results = markRepository.findTopNByOrderByMarksDesc(PageRequest.of(0, 3));

        // Should return exactly 3 records
        assertEquals(3, results.size());

        // Should be in descending order: 92, 85, 60
        assertEquals(92, results.get(0).getMarks());
        assertEquals(85, results.get(1).getMarks());
        assertEquals(60, results.get(2).getMarks());
    }

    @Test
    @DisplayName("findTopNByOrderByMarksDesc: requesting more than available returns all")
    void findTopNByOrderByMarksDesc_requestMoreThanAvailable() {
        List<StudentMark> results = markRepository.findTopNByOrderByMarksDesc(PageRequest.of(0, 100));
        assertEquals(5, results.size());
        // First should be highest
        assertEquals(92, results.get(0).getMarks());
    }
}
