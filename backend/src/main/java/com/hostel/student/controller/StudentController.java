package com.hostel.student.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
import com.hostel.student.dto.StudentDtos;
import com.hostel.student.enums.StudentStatus;
import com.hostel.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Students", description = "Student registration, profiles, and guardian contacts")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a student")
    public ApiResponse<StudentDtos.StudentResponse> createStudent(@Valid @RequestBody StudentDtos.CreateStudentRequest request) {
        return ApiResponse.ok("Student created", studentService.createStudent(request));
    }

    @GetMapping
    @Operation(summary = "List students with pagination and filters")
    public ApiResponse<PageResponse<StudentDtos.StudentResponse>> listStudents(
            @RequestParam Long hostelId,
            @RequestParam(required = false) StudentStatus status,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(studentService.listStudents(hostelId, status, q, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student details")
    public ApiResponse<StudentDtos.StudentResponse> getStudent(@PathVariable Long id) {
        return ApiResponse.ok(studentService.getStudent(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update student profile")
    public ApiResponse<StudentDtos.StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDtos.UpdateStudentRequest request
    ) {
        return ApiResponse.ok("Student updated", studentService.updateStudent(id, request));
    }
}
