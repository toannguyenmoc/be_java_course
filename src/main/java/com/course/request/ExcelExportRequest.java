package com.course.request;

import java.util.List;
import java.util.Map;

public class ExcelExportRequest {
    public String sheetName;
    public String fileName;
    public List<Field> fields;
    public List<Map<String, Object>> data;

    public static class Field {
        public String label;
        public String key;
        public String type; // STRING, NUMBER, DATE, BOOLEAN
    }
}
