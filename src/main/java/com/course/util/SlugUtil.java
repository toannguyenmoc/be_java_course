package com.course.util;

import java.text.Normalizer;

import com.course.repository.CourseRepository;

public class SlugUtil {

	public static String toSlug(String title) {
	    if (title == null) return "";

	    return Normalizer.normalize(title.toLowerCase(), Normalizer.Form.NFD)
	            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
	            .replaceAll("đ", "d")
	            .replaceAll("[^a-z0-9\\s-]", "")
	            .replaceAll("\\s+", "-")
	            .replaceAll("-{2,}", "-")
	            .replaceAll("^-|-$", "");
	}

	 /**
     * Sinh slug duy nhất, check toàn bộ DB để không trùng.
     * @param title Tiêu đề gốc
     * @param courseRepository Repository để check slug tồn tại
     * @return slug duy nhất
     */
    public static String generateUniqueSlug(String title, CourseRepository courseRepository) {
        String baseSlug = toSlug(title);
        String slug = baseSlug;
        int counter = 1;

        // check trong DB cho đến khi slug chưa tồn tại
        while (courseRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }
    
    // Kiểm tra slug hợp lệ
    public static boolean isValid(String slug) {
        return slug != null && slug.matches("^[a-z0-9-]+$");
    }
}
