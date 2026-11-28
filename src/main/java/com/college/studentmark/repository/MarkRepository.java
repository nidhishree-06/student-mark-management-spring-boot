package com.college.studentmark.repository;

import com.college.studentmark.entity.StudentMark;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for StudentMark (S3, S4).
 * Uses JpaRepository<StudentMark, Integer> as required by the spec.
 * The three custom query method names match S4 exactly.
 */
@Repository
public interface MarkRepository extends JpaRepository<StudentMark, Integer> {

    /**
     * S4: Find all marks greater than or equal to a minimum threshold.
     * Spring Data derives the query from the method name automatically.
     */
    List<StudentMark> findByMarksGreaterThanEqual(Integer minMarks);

    /**
     * S4: Find all marks for a given subject, case-insensitive.
     * Spring Data derives the query: WHERE UPPER(subject) = UPPER(?1)
     */
    List<StudentMark> findBySubjectIgnoreCase(String subject);

    /**
     * S4: Find the top N scorers ordered by marks descending.
     *
     * Why @Query is needed: Spring Data interprets "Top" in a derived method name
     * as a "limit 1" instruction, which would ignore the Pageable limit.
     * Using an explicit JPQL query preserves the exact spec method name
     * while letting Pageable control how many rows are returned (S6).
     * Secondary sort by studentId ensures deterministic ordering for tied marks.
     */
    @Query("SELECT m FROM StudentMark m ORDER BY m.marks DESC, m.studentId ASC")
    List<StudentMark> findTopNByOrderByMarksDesc(Pageable pageable);
}
