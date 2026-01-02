package com.junesworld.projectboard.dto.request;

import com.junesworld.projectboard.dto.ArticleCommentDto;
import com.junesworld.projectboard.dto.UserAccountDto;

public record ArticleCommentRequest (Long articleId, String content){

    public static ArticleCommentRequest of(Long articleId, String content) {
        return new ArticleCommentRequest(articleId, content);
    }

    // User의 정보는 댓글의 Request로 부터 받지 못한다. 인증
    //
    public ArticleCommentDto toDto(UserAccountDto userAccountDto) {
        return ArticleCommentDto.of(
                articleId,
                userAccountDto,
                content
        );
    }
}
