package com.course.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CommentLessonResponse {

    private Integer id;               
    private String comment;          
    private Date createdAt;           

    private Integer accountId;        
    private String fullname;   
    private String avatar;    

    private Integer lessonId;   

    private Integer totalLikes;    
    private Integer totalDisLikes;
    
    private Integer parentId;         // Nếu là reply thì có parentId
    private List<CommentLessonResponse> children; // Danh sách reply (nếu có)
}
