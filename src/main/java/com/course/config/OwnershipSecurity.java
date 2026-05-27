package com.course.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.course.repository.ChapterRepository;
import com.course.repository.CourseRepository;
import com.course.repository.LessonRepository;

@Component("ownershipSecurity")
public class OwnershipSecurity {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private LessonRepository lessonRepository;

    public boolean isOwner(String type, Integer id, Integer accountId) {
        return switch (type.toLowerCase()) {
            case "course" -> courseRepository.existsByIdAndAccount_Id(id, accountId);
            case "chapter" -> chapterRepository.existsByIdAndCourse_Account_Id(id, accountId);
            case "lesson" -> lessonRepository.existsByIdAndChapter_Course_Account_Id(id, accountId);
            default -> false;
        };
    }
}

