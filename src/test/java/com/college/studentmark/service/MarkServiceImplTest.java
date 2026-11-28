package com.college.studentmark.service;

import com.college.studentmark.dto.StudentMarkDTO;
import com.college.studentmark.entity.StudentMark;
import com.college.studentmark.exception.BadRequestException;
import com.college.studentmark.exception.ResourceNotFoundException;
import com.college.studentmark.repository.MarkRepository;
import com.college.studentmark.service.impl.MarkServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Service layer tests using Mockito.
 * Tests business logic and validation without hitting the database.
 */
@ExtendWith(MockitoExtension.class)
class MarkServiceImplTest {

    @Mock
    private MarkRepository markRepository;

    @InjectMocks
    private MarkServiceImpl markService;

    private StudentMarkDTO validDTO;
    private StudentMark savedEntity;

    @BeforeEach
    void setUp() {
        validDTO = new StudentMarkDTO(null, "Alice Johnson", "Mathematics", 85,
                LocalDate.of(2026, 3, 15));

        savedEntity = new StudentMark("Alice Johnson", "Mathematics", 85,
                LocalDate.of(2026, 3, 15));
        savedEntity.setStudentId(1);
    }

    // ---- markAdd tests ----

    @Test
    @DisplayName("markAdd: valid DTO saves and returns with generated ID")
    void markAdd_validDTO_success() {
        when(markRepository.save(any(StudentMark.class))).thenReturn(savedEntity);

        StudentMarkDTO result = markService.markAdd(validDTO);

        assertNotNull(result);
        assertEquals(1, result.getStudentId());
        assertEquals("Alice Johnson", result.getStudentName());
        assertEquals("Mathematics", result.getSubject());
        assertEquals(85, result.getMarks());
        verify(markRepository).save(any(StudentMark.class));
    }

    @Test
    @DisplayName("markAdd: marks 101 is rejected with BadRequestException")
    void markAdd_marks101_rejected() {
        validDTO.setMarks(101);
        assertThrows(BadRequestException.class, () -> markService.markAdd(validDTO));
        verify(markRepository, never()).save(any());
    }

    @Test
    @DisplayName("markAdd: marks -1 is rejected with BadRequestException")
    void markAdd_marksNegative_rejected() {
        validDTO.setMarks(-1);
        assertThrows(BadRequestException.class, () -> markService.markAdd(validDTO));
        verify(markRepository, never()).save(any());
    }

    @Test
    @DisplayName("markAdd: blank subject is rejected with BadRequestException")
    void markAdd_blankSubject_rejected() {
        validDTO.setSubject("   ");
        assertThrows(BadRequestException.class, () -> markService.markAdd(validDTO));
        verify(markRepository, never()).save(any());
    }

    @Test
    @DisplayName("markAdd: blank student name is rejected")
    void markAdd_blankName_rejected() {
        validDTO.setStudentName("");
        assertThrows(BadRequestException.class, () -> markService.markAdd(validDTO));
        verify(markRepository, never()).save(any());
    }

    @Test
    @DisplayName("markAdd: null exam date is rejected")
    void markAdd_nullExamDate_rejected() {
        validDTO.setExamDate(null);
        assertThrows(BadRequestException.class, () -> markService.markAdd(validDTO));
        verify(markRepository, never()).save(any());
    }

    // ---- markUpdate / markDelete of missing ID ----

    @Test
    @DisplayName("markUpdate: missing ID throws ResourceNotFoundException")
    void markUpdate_missingId_throwsNotFound() {
        when(markRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> markService.markUpdate(999, validDTO));
    }

    @Test
    @DisplayName("markDelete: missing ID throws ResourceNotFoundException")
    void markDelete_missingId_throwsNotFound() {
        when(markRepository.existsById(999)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> markService.markDelete(999));
    }

    // ---- reportTopScorers tests ----

    @Test
    @DisplayName("reportTopScorers: uses PageRequest.of(0, limit)")
    void reportTopScorers_usesPageRequest() {
        List<StudentMark> topEntities = Arrays.asList(savedEntity);
        when(markRepository.findTopNByOrderByMarksDesc(PageRequest.of(0, 3)))
                .thenReturn(topEntities);

        List<StudentMarkDTO> results = markService.reportTopScorers(3);

        assertEquals(1, results.size());
        verify(markRepository).findTopNByOrderByMarksDesc(eq(PageRequest.of(0, 3)));
    }

    @Test
    @DisplayName("reportTopScorers: limit 0 is rejected")
    void reportTopScorers_limitZero_rejected() {
        assertThrows(BadRequestException.class, () -> markService.reportTopScorers(0));
    }

    @Test
    @DisplayName("reportTopScorers: limit above 100 is rejected")
    void reportTopScorers_limitTooHigh_rejected() {
        assertThrows(BadRequestException.class, () -> markService.reportTopScorers(101));
    }

    // ---- reportThreshold tests ----

    @Test
    @DisplayName("reportThreshold: minMarks outside range is rejected")
    void reportThreshold_invalidMinMarks_rejected() {
        assertThrows(BadRequestException.class, () -> markService.reportThreshold(-1));
        assertThrows(BadRequestException.class, () -> markService.reportThreshold(101));
    }

    // ---- reportSubject tests ----

    @Test
    @DisplayName("reportSubject: blank subject is rejected")
    void reportSubject_blankSubject_rejected() {
        assertThrows(BadRequestException.class, () -> markService.reportSubject(""));
        assertThrows(BadRequestException.class, () -> markService.reportSubject("   "));
    }

    // ---- markGetById ----

    @Test
    @DisplayName("markGetById: missing ID throws ResourceNotFoundException")
    void markGetById_missingId_throwsNotFound() {
        when(markRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> markService.markGetById(999));
    }

    @Test
    @DisplayName("markGetById: existing ID returns DTO")
    void markGetById_existingId_returnsDTO() {
        when(markRepository.findById(1)).thenReturn(Optional.of(savedEntity));

        StudentMarkDTO result = markService.markGetById(1);

        assertEquals(1, result.getStudentId());
        assertEquals("Alice Johnson", result.getStudentName());
    }
}
