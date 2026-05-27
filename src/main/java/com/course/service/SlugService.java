package com.course.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.course.repository.CourseRepository;
import com.course.repository.CategoryRepository;
import com.course.util.SlugUtil;
import com.course.session.SlugSessionTracker;

@Service
@RequiredArgsConstructor
public class SlugService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final SlugSessionTracker slugSessionTracker;

    // Sinh slug duy nhất cho category (toàn hệ thống)
    public String generateUniqueCategorySlug(String title) {
        String baseSlug = SlugUtil.toSlug(title);
        if (!SlugUtil.isValid(baseSlug)) {
            throw new IllegalArgumentException("Slug chỉ chứa a-z, 0-9 và dấu '-'");
        }

        String slug = baseSlug;
        int index = 1;

        while (!isCategorySlugAvailable(slug)) {
            slug = baseSlug + "-" + index++;
        }

        slugSessionTracker.markCategorySlugUsed(slug);
        return slug;
    }

    // Sinh slug duy nhất cho course trong category
    public String generateUniqueCourseSlug(String title, Integer categoryId) {
        String baseSlug = SlugUtil.toSlug(title);
        if (!SlugUtil.isValid(baseSlug)) {
            throw new IllegalArgumentException("Slug chỉ chứa a-z, 0-9 và dấu '-'");
        }

        String slug = baseSlug;
        int index = 1;

        while (!isCourseSlugAvailable(slug)) {
            slug = baseSlug + "-" + index++;
        }

        slugSessionTracker.markCourseSlugUsed(slug, categoryId);
        return slug;
    }

    // Kiểm tra slug category
    public boolean isCategorySlugAvailable(String slug) {
        if (!SlugUtil.isValid(slug)) return false;
        if (slugSessionTracker.isCategorySlugUsed(slug)) return false;
        return !categoryRepository.existsBySlug(slug);
    }

    // Kiểm tra slug course 
    public boolean isCourseSlugAvailable(String slug) {
        if (!SlugUtil.isValid(slug)) return false;
        if (slugSessionTracker.isCourseSlugUsed(slug)) return false;
        return !courseRepository.existsBySlug(slug);
    }

    // Kiểm tra khi cập nhật course
    public boolean isCourseSlugAvailableForUpdate(String slug, Integer courseId) {
        if (!SlugUtil.isValid(slug)) return false;
        return !courseRepository.existsBySlugAndIdNot(slug, courseId);
    }

    // Kiểm tra khi cập nhật category
    public boolean isCategorySlugAvailableForUpdate(String slug, Integer categoryId) {
        if (!SlugUtil.isValid(slug)) return false;
        return !categoryRepository.existsBySlugAndIdNot(slug, categoryId);
    }
}
