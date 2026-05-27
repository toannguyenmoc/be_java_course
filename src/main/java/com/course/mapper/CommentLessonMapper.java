package com.course.mapper;

import java.util.List;

import org.mapstruct.*;
import com.course.model.CommentLesson;
import com.course.model.LikeCommentLesson;
import com.course.request.CommentLessonRequest;
import com.course.response.CommentLessonResponse;
import com.course.util.S3Util;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CommentLessonMapper {

    // Request -> Entity
    @Mapping(source = "parentId", target = "parent.id")
    @Mapping(source = "accountId", target = "account.id")
    @Mapping(source = "lessonId", target = "lesson.id")
    CommentLesson toEntity(CommentLessonRequest request);

    // Entity -> Response
    @Mapping(source = "parent.id", target = "parentId")
    @Mapping(source = "account.id", target = "accountId")
    @Mapping(source = "account.fullname", target = "fullname") 
    @Mapping(source = "lesson.id", target = "lessonId")
//    @Mapping(target = "totalLikes", expression = "java(comment.getLikeCommentLessons() != null ? comment.getLikeCommentLessons().size() : 0)")
    @Mapping(target = "totalLikes", expression = "java(countLikes(comment.getLikeCommentLessons()))")
    @Mapping(target = "totalDisLikes", expression = "java(countDisLikes(comment.getLikeCommentLessons()))")
    @Mapping(target = "children", qualifiedByName = "mapChildren")
    @Mapping(source = ".", target = "avatar", qualifiedByName = "mapAvatar")
    CommentLessonResponse toResponse(CommentLesson comment, @Context S3Util s3Util);



    @Named("mapAvatar")
    default String mapAvatar(CommentLesson comment, @Context S3Util s3Util) {
        if (comment.getAccount() != null) {
            String avatarKey = comment.getAccount().getAvatarUrl();
            if (avatarKey != null && !avatarKey.isBlank()) {
                return s3Util.generatePresignedGetUrl(avatarKey).toString();
            }
        }
        return null;
    }


    List<CommentLessonResponse> toResponseList(List<CommentLesson> comments, @Context S3Util s3Util);


    // Helper method để tính likes
    default int countLikes(List<LikeCommentLesson> likes) {
        return likes != null ? (int) likes.stream().filter(LikeCommentLesson::isStatus).count() : 0;
    }

    default int countDisLikes(List<LikeCommentLesson> likes) {
        return likes != null ? (int) likes.stream().filter(l -> !l.isStatus()).count() : 0;
    }

    List<CommentLesson> toEntityList(List<CommentLessonRequest> requests);

    // Custom map đệ quy tránh vòng lặp, dùng builder
    @Named("mapChildren")
    default List<CommentLessonResponse> mapChildren(List<CommentLesson> children) {
        if (children == null) return null;
        return children.stream()
                .filter(child -> !child.isDeleted()) // CHỈ LẤY COMMENT CHƯA XÓA
                .map(child -> CommentLessonResponse.builder()
                .id(child.getId())
                .comment(child.getComment())
                .createdAt(child.getCreatedAt())
                .parentId(child.getParent() != null ? child.getParent().getId() : null)
                .accountId(child.getAccount() != null ? child.getAccount().getId() : null)
                .fullname(child.getAccount() != null ? child.getAccount().getFullname() : null)
                .lessonId(child.getLesson() != null ? child.getLesson().getId() : null)
                .totalLikes(child.getLikeCommentLessons() != null 
                        ? (int) child.getLikeCommentLessons().stream().filter(LikeCommentLesson::isStatus).count() : 0)
                .totalDisLikes(child.getLikeCommentLessons() != null 
                        ? (int) child.getLikeCommentLessons().stream().filter(l -> !l.isStatus()).count() : 0)
                .children(mapChildren(child.getChildren())) // đệ quy
                .build()
        ).toList();
    }
}
