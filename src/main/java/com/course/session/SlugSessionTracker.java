package com.course.session;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
@Scope(value = "request", proxyMode = ScopedProxyMode.TARGET_CLASS) // mỗi request có 1 phiên riêng
public class SlugSessionTracker {

    private final Set<String> usedCategorySlugs = new HashSet<>();
    private final Set<String> usedCourseSlugs = new HashSet<>();
    private final Map<Integer, Set<String>> usedCourseSlugsByCategory = new HashMap<>();

    public boolean isCategorySlugUsed(String slug) {
        return usedCategorySlugs.contains(slug);
    }

    public void markCategorySlugUsed(String slug) {
        usedCategorySlugs.add(slug);
    }
    
    public boolean isCourseSlugUsed(String slug) {
        return usedCourseSlugs.contains(slug);
    }

    public void markCourseSlugUsed(String slug) {
    	usedCourseSlugs.add(slug);
    }

    public boolean isCourseSlugUsed(String slug, Integer categoryId) {
        return usedCourseSlugsByCategory
                .getOrDefault(categoryId, Set.of())
                .contains(slug);
    }

    public void markCourseSlugUsed(String slug, Integer categoryId) {
        usedCourseSlugsByCategory
                .computeIfAbsent(categoryId, k -> new HashSet<>())
                .add(slug);
    }
}
