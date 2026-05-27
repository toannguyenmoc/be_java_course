package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.Account;
import com.course.model.CommentLesson;
import com.course.model.LikeCommentLesson;
import com.course.request.LikeCommentLessonRequest;
import com.course.response.LikeCommentLessonResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LikeCommentLessonMapper {
    @Mapping(source = "accountId", target = "account", qualifiedByName = "accountIdToAccount")
    @Mapping(source = "commentLessonId", target = "commentLesson", qualifiedByName = "commentLessonIdToCommentLesson")
	LikeCommentLesson toEntity(LikeCommentLessonRequest dto);

    @Named("accountIdToAccount")
    default Account accountIdToAccount(Integer accountId) {
        if (accountId == null) {
            return null;
        }
        Account account = new Account();
        account.setId(accountId);
        return account;
    }

    @Named("commentLessonIdToCommentLesson")
    default CommentLesson commentLessonIdToCommentLesson(Integer commentLessonId) {
        if (commentLessonId == null) {
            return null;
        }
        CommentLesson commentLesson = new CommentLesson();
        commentLesson.setId(commentLessonId);
        return commentLesson;
    }

	@Mapping(target = "accountId", source = "account.id")
	@Mapping(target = "commentLessonId", source = "commentLesson.id")
	LikeCommentLessonResponse toResponse(LikeCommentLesson entity);

	List<LikeCommentLessonResponse> toResponseList(List<LikeCommentLesson> entities);
}
