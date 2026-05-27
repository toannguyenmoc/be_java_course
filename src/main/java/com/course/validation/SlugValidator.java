package com.course.validation;

import org.springframework.stereotype.Component;
import com.course.repository.CourseRepository;
import com.course.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SlugValidator {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;

    public boolean isCourseSlugAvailable(String slug, Integer categoryId) {
        if (slug == null || slug.trim().isEmpty() || categoryId == null) return false;
        return !courseRepository.existsBySlugAndCategoryId(slug.trim(), categoryId);
    }

    public boolean isCourseSlugAvailableForUpdate(String slug, Integer courseId, Integer categoryId) {
        if (slug == null || slug.trim().isEmpty() || courseId == null || categoryId == null) return false;
        return !courseRepository.existsBySlugAndCategoryIdAndIdNot(slug.trim(), categoryId, courseId);
    }

    public boolean isCategorySlugAvailable(String slug) {
        if (slug == null || slug.trim().isEmpty()) return false;
        return !categoryRepository.existsBySlug(slug.trim());
    }

    public boolean isCategorySlugAvailableForUpdate(String slug, Integer categoryId) {
        if (slug == null || slug.trim().isEmpty() || categoryId == null) return false;
        return !categoryRepository.existsBySlugAndIdNot(slug.trim(), categoryId);
    }

    // Có thể mở rộng thêm:
    // public boolean isLessonSlugAvailable(...)
    // public boolean isBlogSlugAvailable(...)
}
