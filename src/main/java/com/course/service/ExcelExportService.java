package com.course.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.course.request.ExcelExportRequest;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class ExcelExportService {

    public byte[] export(ExcelExportRequest request) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(request.sheetName != null ? request.sheetName : "Sheet1");

            // Header
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < request.fields.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(request.fields.get(i).label);
            }

            // Data
            CreationHelper createHelper = workbook.getCreationHelper();
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

            for (int i = 0; i < request.data.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Map<String, Object> rowData = request.data.get(i);

                for (int j = 0; j < request.fields.size(); j++) {
                    ExcelExportRequest.Field field = request.fields.get(j);
                    Object value = rowData.get(field.key);
                    Cell cell = row.createCell(j);

                    if (value == null) {
                        cell.setBlank();
                    } else {
                        switch (field.type.toUpperCase()) {
                            case "NUMBER" -> cell.setCellValue(Double.parseDouble(value.toString()));
                            case "BOOLEAN" -> cell.setCellValue(Boolean.parseBoolean(value.toString()));
                            case "DATE" -> {
                                cell.setCellStyle(dateStyle);
                                try {
                                    Date date = new SimpleDateFormat("dd/MM/yyyy").parse(value.toString());
                                    cell.setCellValue(date);
                                } catch (Exception e) {
                                    cell.setCellValue(value.toString());
                                }
                            }
                            default -> cell.setCellValue(value.toString());
                        }
                    }
                }
            }

            // Auto-size columns
            for (int i = 0; i < request.fields.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
