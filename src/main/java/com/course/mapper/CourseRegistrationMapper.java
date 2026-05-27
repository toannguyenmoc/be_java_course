package com.course.mapper;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.Chapter;
import com.course.model.CourseRegistration;
import com.course.model.Lesson;
import com.course.model.ProgressVideo;
import com.course.response.CourseRegistrationResponse;
import com.course.service.iface.ICourseService;

@Mapper(componentModel = "spring", uses = {CourseMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseRegistrationMapper {

    @Mapping(source = "account.id", target = "accountId")
    // @Mapping(source = "course", target = "course") // MapStruct sẽ tự động dùng CourseMapper
    @Mapping(target = "course", 
            expression = "java(iCourseService.findById(entity.getCourse().getId()))")
    @Mapping(target = "currentLessonId", 
            expression = "java(getCurrentLessonId(entity))")
    @Mapping(target = "studentName", source = "account.fullname")
    CourseRegistrationResponse toResponse(CourseRegistration entity, @Context ICourseService iCourseService);
    // CourseRegistrationResponse toResponse(CourseRegistration entity);

    

    List<CourseRegistrationResponse> toResponseList(List<CourseRegistration> entities, @Context ICourseService iCourseService);

    default Integer getCurrentLessonId(CourseRegistration entity) {

        if (entity == null || entity.getCourse() == null) {
            return null;
        }

        Integer accountId = entity.getAccount() != null ? entity.getAccount().getId() : null;

        List<Chapter> chapters = Optional.ofNullable(entity.getCourse().getChapters())
                .orElse(Collections.emptyList());

        // === Tìm bài user đang học dở ===
        Optional<Lesson> current = chapters.stream()
            .filter(ch -> Boolean.TRUE.equals(ch.isActive()))
            .sorted(Comparator.comparingInt(Chapter::getChapterOrder))
            .flatMap(ch ->
                Optional.ofNullable(ch.getLessons())
                        .orElse(Collections.emptyList())
                        .stream()
            )
            .filter(ls -> Boolean.TRUE.equals(ls.isActive()))
            .filter(ls -> {
                List<ProgressVideo> list = Optional.ofNullable(ls.getProgressVideos())
                        .orElse(Collections.emptyList());
                return list.stream().anyMatch(pv ->
                    pv.getAccount() != null &&
                    pv.getAccount().getId().equals(accountId) &&
                    !pv.isStatus()
                );
            })
            .findFirst();

        if (current.isPresent()) {
            return current.get().getId();
        }

        // === Nếu chưa học bài nào: tìm bài active đầu tiên ===
        return chapters.stream()
            .filter(ch -> Boolean.TRUE.equals(ch.isActive()))
            .sorted(Comparator.comparingInt(Chapter::getChapterOrder))
            .flatMap(ch ->
                Optional.ofNullable(ch.getLessons())
                        .orElse(Collections.emptyList())
                        .stream()
            )
            .filter(ls -> Boolean.TRUE.equals(ls.isActive()))
            .map(Lesson::getId)
            .findFirst()
            .orElse(null);
    }






}
