package com.courseregdiu.course.controller;

import com.courseregdiu.common.response.ApiResponse;
import com.courseregdiu.course.dto.CourseDto;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.course.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseDto>>> getCourses(
            @RequestParam(required = false) UUID semesterId,
            @RequestParam(required = false) String batch,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "false") boolean eligibleOnly
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                courseService.getCourses(semesterId, batch, query, category, eligibleOnly)
        ));
    }

    @GetMapping("/semesters")
    public ResponseEntity<ApiResponse<List<SemesterDto>>> getSemesters() {
        return ResponseEntity.ok(ApiResponse.ok(courseService.getAllSemesters()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseDto>> getCourseById(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID semesterId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.getCourseById(id, semesterId)));
    }
}
