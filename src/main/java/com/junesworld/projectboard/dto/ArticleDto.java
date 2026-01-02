package com.junesworld.projectboard.dto;

import com.junesworld.projectboard.domain.Article;
import com.junesworld.projectboard.domain.UserAccount;

import java.io.Serializable;
import java.time.LocalDateTime;

// 모든 필드가 가지고 있게 했음(Entity가 가지고 있는 주요 정보)
// Entity로 부터 받을 정보를 쭉 열람
// 응답 할 때 무엇을 보내줄지 선택 후 가공
public record ArticleDto(
        Long id,
        UserAccountDto userAccountDto, // 회원정보
        String title,
        String content,
        String hashtag,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime modifiedAt,
        String modifiedBy
) {
    public static ArticleDto of(UserAccountDto userAccountDto, String title, String content, String hashtag) {
        return new ArticleDto(null, userAccountDto, title, content, hashtag, null, null, null, null);
    }
    // 생성자 생성
    public static ArticleDto of(Long id, UserAccountDto userAccountDto, String title, String content, String hashtag, LocalDateTime createdAt, String createdBy, LocalDateTime modifiedAt, String modifiedBy) {
        return new ArticleDto(id, userAccountDto, title, content, hashtag, createdAt, createdBy, modifiedAt, modifiedBy);
    }

    // 자기 자신을 Entity로 부터 반환
    // Entity를 입력하면 DTO로 반환
    public static ArticleDto from(Article entity) {
        return new ArticleDto(
                entity.getId(),
                UserAccountDto.from(entity.getUserAccount()),
                entity.getTitle(),
                entity.getContent(),
                entity.getHashtag(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getModifiedAt(),
                entity.getModifiedBy()
        );
    }

    // DTO로 부터 Entity 생성
    // Article(Domain만 가짐)은 DTO를 몰라도 된다
    // Article이 바뀌면 DTO는 변경되지만 반대는 영향 받지 X
    public Article toEntity(UserAccount userAccount) {
        return Article.of(
                userAccount,
                title,
                content,
                hashtag
        );
    }
}
