package com.junesworld.projectboard.domain;

//import jakarta.persistence.*;
import lombok.*;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.*;

import org.springframework.data.annotation.*;
// import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.Objects;

// @NoArgsConstructor(access = AccessLevel.PROTECTED) -> protected
@Getter // 접근 가능
@ToString(callSuper = true) // 출력
@Table(indexes = { // Index = 검색기능을 위해 설정
        @Index(columnList = "content"),
        @Index(columnList = "createdAt"),
        @Index(columnList = "createdBy")
})
@Entity
public class ArticleComment extends AuditingFields {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @ManyToOne(optional = false) // cascade default None 댓글을 지웠을 때 게시물 영향 X
    private Article article; // 게시글(ID)

    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "userId")
    private UserAccount userAccount;

    // if 연관관계 mapping X
    // @Setter private Long articleId;

    @Setter
    @Column(nullable = false, length = 500)
    private String content;

//    @CreatedDate
//    @Column(nullable = false)
//    private LocalDateTime createdAt;
//
//    @CreatedBy
//    @Column(nullable = false, length = 100)
//    private String createdBy;
//
//    @LastModifiedDate
//    @Column(nullable = false)
//    private LocalDateTime modifiedAt;
//
//    @LastModifiedBy
//    @Column(nullable = false, length = 100)
//    private String modifiedBy;

    protected ArticleComment(){ // @Lombok @NoArgsConstructor(access = AccessLevel.PROTECTED)

    }

    private ArticleComment(Article article, UserAccount userAccount, String content) {
        this.article = article;
        this.userAccount = userAccount;
        this.content = content;
    }

    public static ArticleComment of(Article article, UserAccount userAccount, String content) {

        return new ArticleComment(article, userAccount, content);
    }

    // 동일성, 동등성 검사
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof ArticleComment that)) return false;
        return  this.getId() != null && this.getId().equals(that.getId());
    }

    // ID Not Null Check!
    @Override
    public int hashCode() {

        return Objects.hash(this.getId());
    }
}
