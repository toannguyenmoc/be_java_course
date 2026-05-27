package com.course.util;

import java.net.URI;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.course.model.Account;
import com.course.model.Commission;
import com.course.response.CommissionResponse;

public class PaymentUtil {

    /**
     * Tính số tiền hoa hồng được hưởng dựa trên tài khoản và số tiền giao dịch.
     *
     * @param account Tài khoản hoa hồng (chứa danh sách Commission)
     * @param amount  Số tiền giao dịch gốc (VD: giá khóa học...)
     * @return Số tiền hoa hồng được tính ra (double)
     */
    public static double calculateCommission(Account account, double amount) {
        if (account == null || account.getCommissions() == null || account.getCommissions().isEmpty()) {
            return 0.0; // không có dữ liệu -> hoa hồng = 0
        }

        Date now = new Date();

        // Tìm commission mới nhất có applicableDate <= hôm nay
        Optional<Commission> latestCommission = account.getCommissions().stream()
                .filter(c -> c.getApplicableDate() != null && !c.getApplicableDate().after(now))
                .max(Comparator.comparing(Commission::getApplicableDate));

        // Lấy phần trăm hoa hồng, mặc định 0 nếu không có
        double commissionPercent = latestCommission
                .map(Commission::getCommissionPercent)
                .orElse(0.0);

        // Tính tiền hoa hồng
        return amount * commissionPercent / 100;
    }

    /**
     * Lấy danh sách tham số query từ URL và chuyển thành Map<String, String>.
     * @param url URL chứa query cần tách (vd: "https://domain.com?key=value&x=y")
     * @return Map chứa các cặp key-value trong query string.
     * @throws Exception nếu URL không hợp lệ hoặc lỗi parse URL.
     */
    public static Map<String, String> getQueryParams(String url) throws Exception {
        Map<String, String> params = new HashMap<>();

        URL urlObj = new URI(url).toURL();
        String query = urlObj.getQuery(); // phần sau dấu "?"

        if (query == null || query.isEmpty()) {
            return params; // không có query → trả map rỗng
        }

        for (String param : query.split("&")) {
            if (param.isEmpty())
                continue;

            // chỉ tách tại dấu "=" đầu tiên (tránh lỗi khi value chứa "=")
            String[] pair = param.split("=", 2);

            String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            String value = pair.length > 1
                    ? URLDecoder.decode(pair[1], StandardCharsets.UTF_8)
                    : "";

            params.put(key, value);
        }

        return params;
    }

    public static double getCommission(List<CommissionResponse> list) {
        if (list == null || list.isEmpty()) return 0.0;

        LocalDate today = LocalDate.now();

        return list.stream()
                // 1. Lọc theo applicable_date <= hôm nay
                .filter(item -> {
                    LocalDate date = toLocalDate(item.getApplicableDate());
                    return !date.isAfter(today);
                })
                // 2. Sắp xếp theo applicable_date DESC, sau đó created_at DESC
                .sorted(Comparator
                        .comparing((CommissionResponse item) ->
                                toLocalDate(item.getApplicableDate()))
                        .reversed()
                        .thenComparing(item ->
                                toLocalDateTime(item.getCreatedAt()),
                                Comparator.reverseOrder())
                )
                .findFirst()
                .map(CommissionResponse::getCommissionPercent)
                .orElse(0.0);
    }

    private static LocalDate toLocalDate(Date date) {
        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate();
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }




}
