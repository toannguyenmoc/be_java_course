package com.course.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.course.payload.PaginationResponse;
import com.course.request.CertificateTypeRequest;
import com.course.response.CertificateTypeResponse;
import com.course.service.iface.ICertificateTypeService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/certificateTypes")
public class CertificateTypeController {
	@Autowired
	private ICertificateTypeService iCertificateTypeService;
	
	@GetMapping
    public ResponseEntity<PaginationResponse<CertificateTypeResponse>> getFilteredCertificates(
            @RequestParam(name = "name", required = false) String name,
            @PageableDefault(sort = "id", direction = Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(iCertificateTypeService.findAll(
                pageable, name
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CertificateTypeResponse> getCertificateTypeById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCertificateTypeService.findById(id));
    }

    @PostMapping
    public ResponseEntity<CertificateTypeResponse> create(@Valid @RequestBody CertificateTypeRequest request) {
        return ResponseEntity.ok(iCertificateTypeService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CertificateTypeResponse> update(
            @PathVariable("id") Integer id,
            @Valid @RequestBody CertificateTypeRequest request
    ) {
        return ResponseEntity.ok(iCertificateTypeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CertificateTypeResponse> delete(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCertificateTypeService.delete(id));
    }

}
