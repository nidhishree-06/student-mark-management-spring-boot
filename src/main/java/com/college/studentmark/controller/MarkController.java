package com.college.studentmark.controller;

import com.college.studentmark.dto.StudentMarkDTO;
import com.college.studentmark.service.MarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * REST controller for StudentMark CRUD and report operations (S8, G2, G3).
 * Base path: /api/v1/marks (plural resource URI as required by G3).
 * Method names match the spec operations for easy traceability during viva.
 */
@RestController
@RequestMapping("/api/v1/marks")
@Validated
@Tag(name = "Student Marks", description = "CRUD and report operations for student marks")
public class MarkController {

    private final MarkService markService;

    // Constructor injection
    public MarkController(MarkService markService) {
        this.markService = markService;
    }

    /**
     * S8: MarkAdd — POST /api/v1/marks
     * Creates a new student mark record.
     * Returns 201 Created with a Location header pointing to the new resource.
     */
    @PostMapping
    @Operation(summary = "Add a new student mark", description = "Creates a new student mark record")
    @ApiResponse(responseCode = "201", description = "Student mark created successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    public ResponseEntity<StudentMarkDTO> markAdd(@Valid @RequestBody StudentMarkDTO dto) {
        StudentMarkDTO created = markService.markAdd(dto);
        // Build the Location header URI for the newly created resource
        URI location = URI.create("/api/v1/marks/" + created.getStudentId());
        return ResponseEntity.created(location).body(created);
    }

    /**
     * S8: MarkDisplay — GET /api/v1/marks
     * Returns all student mark records.
     */
    @GetMapping
    @Operation(summary = "List all student marks", description = "Returns all student mark records")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all marks")
    public ResponseEntity<List<StudentMarkDTO>> markDisplay() {
        return ResponseEntity.ok(markService.markDisplay());
    }

    /**
     * S8: MarkGetById — GET /api/v1/marks/{studentId}
     * Returns a single student mark by its ID.
     */
    @GetMapping("/{studentId}")
    @Operation(summary = "Get a student mark by ID", description = "Returns a single student mark record")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the mark")
    @ApiResponse(responseCode = "404", description = "Student mark not found")
    public ResponseEntity<StudentMarkDTO> markGetById(@PathVariable Integer studentId) {
        return ResponseEntity.ok(markService.markGetById(studentId));
    }

    /**
     * S8: MarkUpdate — PUT /api/v1/marks/{studentId}
     * Updates an existing student mark. The path ID wins; any ID in the body is ignored.
     */
    @PutMapping("/{studentId}")
    @Operation(summary = "Update a student mark", description = "Updates an existing student mark record")
    @ApiResponse(responseCode = "200", description = "Student mark updated successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "404", description = "Student mark not found")
    public ResponseEntity<StudentMarkDTO> markUpdate(
            @PathVariable Integer studentId,
            @Valid @RequestBody StudentMarkDTO dto) {
        return ResponseEntity.ok(markService.markUpdate(studentId, dto));
    }

    /**
     * S8: MarkDelete — DELETE /api/v1/marks/{studentId}
     * Deletes a student mark. Returns 204 No Content (empty body).
     */
    @DeleteMapping("/{studentId}")
    @Operation(summary = "Delete a student mark", description = "Deletes a student mark record")
    @ApiResponse(responseCode = "204", description = "Student mark deleted successfully")
    @ApiResponse(responseCode = "404", description = "Student mark not found")
    public ResponseEntity<Void> markDelete(@PathVariable Integer studentId) {
        markService.markDelete(studentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * S8: Rep: Threshold — GET /api/v1/marks/reports/threshold?minMarks=
     * Returns all marks greater than or equal to the given minimum.
     */
    @GetMapping("/reports/threshold")
    @Operation(summary = "Report: marks above threshold",
               description = "Returns all marks >= minMarks")
    @ApiResponse(responseCode = "200", description = "Report generated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid minMarks parameter")
    public ResponseEntity<List<StudentMarkDTO>> reportThreshold(
            @RequestParam Integer minMarks) {
        return ResponseEntity.ok(markService.reportThreshold(minMarks));
    }

    /**
     * S8: Rep: Subject — GET /api/v1/marks/reports/subject?subject=
     * Returns all marks for a given subject (case-insensitive).
     */
    @GetMapping("/reports/subject")
    @Operation(summary = "Report: marks by subject",
               description = "Returns all marks for a given subject (case-insensitive)")
    @ApiResponse(responseCode = "200", description = "Report generated successfully")
    @ApiResponse(responseCode = "400", description = "Subject parameter is blank")
    public ResponseEntity<List<StudentMarkDTO>> reportSubject(
            @RequestParam String subject) {
        return ResponseEntity.ok(markService.reportSubject(subject));
    }

    /**
     * S8: Rep: TopScorers — GET /api/v1/marks/reports/top?limit=
     * Returns the top N scorers. Default limit is 5 if not provided.
     */
    @GetMapping("/reports/top")
    @Operation(summary = "Report: top scorers",
               description = "Returns the top N scorers ordered by marks descending")
    @ApiResponse(responseCode = "200", description = "Report generated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid limit parameter")
    public ResponseEntity<List<StudentMarkDTO>> reportTopScorers(
            @RequestParam(defaultValue = "5") Integer limit) {
        return ResponseEntity.ok(markService.reportTopScorers(limit));
    }
}
