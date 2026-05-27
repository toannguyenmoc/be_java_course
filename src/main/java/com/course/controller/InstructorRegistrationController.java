package com.course.controller;

import com.course.enums.RegistrationStatus;
import com.course.request.ApprovalRequest;
import com.course.request.InstructorRegistrationRequest;
import com.course.response.CccdResponse;
import com.course.response.InstructorRegistrationResponse;
import com.course.service.FptOcrService;
import com.course.service.iface.IInstructorRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/instructor-registration")
@RequiredArgsConstructor
public class InstructorRegistrationController {
    private final IInstructorRegistrationService registrationService;
    private final FptOcrService fptOcrService;
    
    @PostMapping("/scan")
    public CccdResponse scanCccd(
        @RequestParam MultipartFile frontImage,
        @RequestParam MultipartFile backImage
    ) {
        return fptOcrService.scanCccd(frontImage, backImage);
    }
    
    
    @PostMapping("/submit/{accountId}")
    public ResponseEntity<?> submitRegistration(@PathVariable Integer accountId, 
                                                @RequestBody InstructorRegistrationRequest request) {
        return ResponseEntity.ok(registrationService.submitRegistration(accountId, request));
    }

    @GetMapping("/my-request/{accountId}")
    public ResponseEntity<?> getMyRequest(@PathVariable Integer accountId) {
        return ResponseEntity.ok(registrationService.getMyRegistration(accountId));
    }

    // --- ADMIN ---

    @GetMapping("/admin/list")
    public ResponseEntity<Page<InstructorRegistrationResponse>> getAllRegistrations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) RegistrationStatus status) {
        
        return ResponseEntity.ok(registrationService.getRegistrationsForAdmin(
                status, 
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        ));
    }

    @PutMapping("/admin/process/{id}")
    public ResponseEntity<?> processRegistration(@PathVariable Integer id, 
                                                 @RequestBody ApprovalRequest request) {
        registrationService.processRegistration(id, request.isApproved(), request.getReason());
        return ResponseEntity.ok("Processed successfully");
    }
}
