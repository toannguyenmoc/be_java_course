package com.course.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.request.CertificateRequest;
import com.course.response.CertificateResponse;
import com.course.payload.PaginationResponse;
import com.course.service.iface.ICertificateService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/certificate")
public class CertificateController {

    @Autowired
    private ICertificateService iCertificateService;

    // Lấy danh sách certificates có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<CertificateResponse>> getFilteredCertificates(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "issuer", required = false) String issuer,
            @RequestParam(name = "issuedFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date issuedFrom,
            @RequestParam(name = "issuedTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date issuedTo,
            @RequestParam(name = "createdFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iCertificateService.findAll(
                pageable, name, issuer, issuedFrom, issuedTo, createdFrom, createdTo
        ));
    }

    // Lấy chi tiết 1 certificate
    @GetMapping("/{id}")
    public ResponseEntity<CertificateResponse> getCertificateById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCertificateService.findById(id));
    }

    // Tạo mới certificate
//    @PostMapping
//    public ResponseEntity<CertificateResponse> createCertificate(@Valid @RequestBody CertificateRequest request) {
//        return ResponseEntity.ok(iCertificateService.create(request));
//    }

    // Cập nhật certificate
    @PutMapping("/{id}") 
    public ResponseEntity<CertificateResponse> updateCertificate(
            @PathVariable("id") Integer id,
            @Valid @RequestBody CertificateRequest request
    ) {
        return ResponseEntity.ok(iCertificateService.update(id, request));
    }

    // Xóa certificate
    @DeleteMapping("/{id}")
    public ResponseEntity<CertificateResponse> deleteCertificate(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCertificateService.delete(id));
    }
}
