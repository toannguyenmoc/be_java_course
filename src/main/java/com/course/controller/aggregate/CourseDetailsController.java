package com.course.controller.aggregate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.response.aggregate.CourseDetailsResponse;
import com.course.service.iface.ICourseService;

@RestController
@RequestMapping("/api/course-details")
public class CourseDetailsController {

    @Autowired
    private ICourseService courseService;

    @GetMapping("/{id}")
    public ResponseEntity<CourseDetailsResponse> getCourseDetails(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(courseService.findDetailsById(id));
    }
}
