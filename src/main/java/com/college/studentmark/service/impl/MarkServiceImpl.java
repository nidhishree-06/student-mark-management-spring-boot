package com.college.studentmark.service.impl;

import com.college.studentmark.dto.StudentMarkDTO;
import com.college.studentmark.entity.StudentMark;
import com.college.studentmark.exception.BadRequestException;
import com.college.studentmark.exception.ResourceNotFoundException;
import com.college.studentmark.repository.MarkRepository;
import com.college.studentmark.service.MarkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of MarkService (S7).
 * Contains all business logic, validation, and entity-DTO mapping.
 * Controllers never see the entity; only DTOs cross the boundary.
 *
 * @Transactional ensures each write operation runs in a single DB transaction.
 * readOnly=true on reads lets Hibernate skip dirty-checking for better performance.
 */
@Service
public class MarkServiceImpl implements MarkService {

    private static final Logger log = LoggerFactory.getLogger(MarkServiceImpl.class);

    private final MarkRepository markRepository;

    // Constructor injection (no @Autowired needed when there is only one constructor)
    public MarkServiceImpl(MarkRepository markRepository) {
        this.markRepository = markRepository;
    }

    @Override
    @Transactional
    public StudentMarkDTO markAdd(StudentMarkDTO dto) {
        // Service-level validation (authoritative, runs even without the controller)
        validateMarkDTO(dto);

        StudentMark entity = toEntity(dto);
        StudentMark saved = markRepository.save(entity);
        log.info("Added student mark with ID {}", saved.getStudentId());
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> markDisplay() {
        return markRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentMarkDTO markGetById(Integer studentId) {
        StudentMark entity = markRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student mark not found with ID: " + studentId));
        return toDTO(entity);
    }

    @Override
    @Transactional
    public StudentMarkDTO markUpdate(Integer studentId, StudentMarkDTO dto) {
        // Verify the record exists before updating
        StudentMark existing = markRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student mark not found with ID: " + studentId));

        // Service-level validation
        validateMarkDTO(dto);

        // Update fields — the path ID wins, body ID is ignored (G14)
        existing.setStudentName(dto.getStudentName().trim());
        existing.setSubject(dto.getSubject().trim());
        existing.setMarks(dto.getMarks());
        existing.setExamDate(dto.getExamDate());

        StudentMark updated = markRepository.save(existing);
        log.info("Updated student mark with ID {}", studentId);
        return toDTO(updated);
    }

    @Override
    @Transactional
    public void markDelete(Integer studentId) {
        // Verify the record exists before deleting (spec says 404 if missing)
        if (!markRepository.existsById(studentId)) {
            throw new ResourceNotFoundException(
                    "Student mark not found with ID: " + studentId);
        }
        markRepository.deleteById(studentId);
        log.info("Deleted student mark with ID {}", studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> reportThreshold(Integer minMarks) {
        // Validate minMarks range
        if (minMarks == null || minMarks < 0 || minMarks > 100) {
            throw new BadRequestException(
                    "minMarks must be between 0 and 100");
        }
        return markRepository.findByMarksGreaterThanEqual(minMarks)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> reportSubject(String subject) {
        // Validate subject is not blank
        if (subject == null || subject.trim().isEmpty()) {
            throw new BadRequestException("Subject must not be blank");
        }
        return markRepository.findBySubjectIgnoreCase(subject.trim())
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> reportTopScorers(Integer limit) {
        // Validate limit range (S6: Pageable with PageRequest)
        if (limit == null || limit < 1 || limit > 100) {
            throw new BadRequestException(
                    "Limit must be between 1 and 100");
        }
        // S6: Use PageRequest.of(0, limit) to control how many top scorers are returned
        return markRepository.findTopNByOrderByMarksDesc(PageRequest.of(0, limit))
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ---- Private mapping helpers ----

    /**
     * Service-level validation (runs even without the controller's @Valid).
     * Throws BadRequestException with a clear message for each violation.
     */
    private void validateMarkDTO(StudentMarkDTO dto) {
        if (dto.getStudentName() == null || dto.getStudentName().trim().isEmpty()) {
            throw new BadRequestException("Student name is required");
        }
        if (dto.getSubject() == null || dto.getSubject().trim().isEmpty()) {
            throw new BadRequestException("Subject is required");
        }
        if (dto.getMarks() == null || dto.getMarks() < 0 || dto.getMarks() > 100) {
            throw new BadRequestException("Marks must be between 0 and 100");
        }
        if (dto.getExamDate() == null) {
            throw new BadRequestException("Exam date is required");
        }
    }

    /** Converts a DTO to an entity. Trims name and subject before saving. */
    private StudentMark toEntity(StudentMarkDTO dto) {
        StudentMark entity = new StudentMark();
        entity.setStudentName(dto.getStudentName().trim());
        entity.setSubject(dto.getSubject().trim());
        entity.setMarks(dto.getMarks());
        entity.setExamDate(dto.getExamDate());
        return entity;
    }

    /** Converts an entity to a DTO. */
    private StudentMarkDTO toDTO(StudentMark entity) {
        return new StudentMarkDTO(
                entity.getStudentId(),
                entity.getStudentName(),
                entity.getSubject(),
                entity.getMarks(),
                entity.getExamDate()
        );
    }
}
