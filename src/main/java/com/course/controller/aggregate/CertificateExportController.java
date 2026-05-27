package com.course.controller.aggregate;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.course.repository.CertificateRepository;
import com.course.request.CertificateRequest;
import com.course.response.CertificateResponse;
import com.course.response.aggregate.CertificateInfoResponse;
import com.course.service.iface.ICertificateService;
import com.course.util.CloudinaryUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateExportController {

    private final CloudinaryUtil cloudinaryUtil;
    private final CertificateRepository certificateRepository;
    private final ICertificateService iCertificateService;
    
    // Upload chứng nhận PDF trực tiếp lên Cloudinary
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadCertificate(@RequestParam("file") MultipartFile file) {
        String url = cloudinaryUtil.uploadFile(file, "certificates");

        Map<String, String> result = new HashMap<>();
        result.put("url", url); // link public Cloudinary
        return ResponseEntity.ok(result);
    }

    @PostMapping("/save-info")
    public ResponseEntity<CertificateResponse> saveCertificateInfo(
            @RequestBody CertificateRequest request,
            @RequestParam("certificateUrl") String certificateUrl) {

        return ResponseEntity.ok(iCertificateService.create(request, certificateUrl));
    }

    @GetMapping("/view")
    public ResponseEntity<Void> viewCertificate(@RequestParam("uuid") String uuid) {
        String url = certificateRepository.findImageUrlByUuid(uuid);
        if (url == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(302)
                .header("Location", url)
                .build();
    }
    
    @GetMapping("/check")
    public ResponseEntity<Void> checkCertificate(
            @RequestParam("courseRegistrationId") Integer courseRegistrationId) {
        CertificateResponse response = iCertificateService.checkCertificate(courseRegistrationId);

        if (response != null) {
            return ResponseEntity.status(302)
                    .header("Location", "/api/certificates/view?uuid=" + response.getUuid())
                    .build();
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{courseRegistrationId}")
    public ResponseEntity<CertificateInfoResponse> getCertificateInfo(
            @PathVariable("courseRegistrationId") Integer courseRegistrationId) {
        CertificateInfoResponse response = iCertificateService.getCertificateInfo(courseRegistrationId);
        return ResponseEntity.ok(response);
    }

}
