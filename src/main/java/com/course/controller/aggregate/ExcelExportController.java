package com.course.controller.aggregate;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.course.request.ExcelExportRequest;
import com.course.service.ExcelExportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExcelExportController {

    private final ExcelExportService excelService;

    @PostMapping("/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestBody ExcelExportRequest request) throws Exception {
        byte[] excelBytes = excelService.export(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.builder("attachment")
            .filename(request.fileName != null ? request.fileName : "export.xlsx")
            .build());

        return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
    }
}
