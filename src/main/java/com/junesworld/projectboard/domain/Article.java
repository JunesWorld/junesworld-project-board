package com.junesworld.projectboard.domain;

//import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.catalina.User;
import org.springframework.data.annotation.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
//import org.springframework.data.annotation.Id;
import javax.persistence.*;
import javax.persistence.Id;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter // 접근 가능
@ToString(callSuper = true) // 출력 : AuditingFields(생성일시, 생성자 등등)
@Table(indexes = { // 검색
        @Index(columnList = "title"),
        @Index(columnList = "hashtag"),
        @Index(columnList = "createdAt"),
        @Index(columnList = "createdBy")
})
@Entity // 1도메인 클래스 == 1 테이블 매칭되도록 설계
public class Article extends AuditingFields {

    @Id // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Primary Key Auto Increment
    private Long id;

    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "userId")
    private UserAccount userAccount;

    @Setter // 도메인에서 수정 가능하도록. 자동으로 바꿔주는 것을 방지.
    @Column(nullable = false)
    private String title;

    @Setter
    @Column(nullable = false, length = 100000)
    private String content;

    @Setter private String hashtag;

    // 양방향 바인딩 : article에 연관되어 있는 comment는 중복을 허용하지 않고 여기서 ListUP
    // List, Map으로도 할 수 있다.
    // Migration 시 불편
    @ToString.Exclude // 순환참조 방어 : ArticleComment <-> Article , 연결고리 끝는
    @OrderBy("createdAt DESC") // 시간 순 정렬
    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL)
    private final Set<ArticleComment> articleComments = new LinkedHashSet<>();

    // AuditingFields 로 공통필드 관리
    // meta data는 JPA가 자동으로 변경 가능하도록 해야하기 때문에 걸어주지 않는다. --> meta data는 JpaConfig로 이동.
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

    protected Article() {

    }

    // 생성자 필수값
    private Article(UserAccount userAccount, String title, String content, String hashtag) {
        this.userAccount = userAccount;
        this.title = title;
        this.content = content;
        this.hashtag = hashtag;
    }

    public static Article of(UserAccount userAccount, String title, String content, String hashtag) {
        return new Article(userAccount, title, content, hashtag);
    }

    // 동일성, 동등성 검사
    // equals(), hashcode()에서 필드 접근을 Getter로 바꾸기
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Article that)) return false;
        return this.getId() != null && this.getId().equals(that.getId()); // id가 부여되지않았다면 다른 것으로 보겠다, 처리하지 않겠다
    }

    @Override
    public int hashCode() {

        return Objects.hash(this.getId());
    }
}
