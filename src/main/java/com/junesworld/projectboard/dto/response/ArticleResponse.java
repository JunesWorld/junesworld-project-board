package com.junesworld.projectboard.dto.response;

import com.junesworld.projectboard.dto.ArticleDto;

import java.io.Serializable;
import java.time.LocalDateTime;

// 게시글
// 정보의 일부만 가지고 가공해서 만듬
// 댓글 요청하는 컨트롤러에서만 사용
public record ArticleResponse(
        Long id,
        String title,
        String content,
        String hashtag,
        LocalDateTime createdAt,
        String email,
        String nickname
) implements Serializable {

    public static ArticleResponse of(Long id, String title, String content, String hashtag, LocalDateTime createdAt, String email, String nickname) {
        return new ArticleResponse(id, title, content, hashtag, createdAt, email, nickname);
    }

    // ArticleCommentDto를 먼저 받아서 nickname이 없다면 userId, but nickname이 우선순위
    public static ArticleResponse from(ArticleDto dto) {
        String nickname = dto.userAccountDto().nickname();
        if (nickname == null || nickname.isBlank()) {
            nickname = dto.userAccountDto().userId();
        }

        return new ArticleResponse(
                dto.id(),
                dto.title(),
                dto.content(),
                dto.hashtag(),
                dto.createdAt(),
                dto.userAccountDto().email(),
                nickname
        );
    }

}