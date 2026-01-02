package com.junesworld.projectboard.repository.querydsl;

import com.junesworld.projectboard.domain.Article;
import com.junesworld.projectboard.domain.QArticle;
import com.querydsl.jpa.JPQLQuery;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;

import java.util.List;

public class ArticleRepositoryCustomImpl extends QuerydslRepositorySupport implements ArticleRepositoryCustom {

    // constructor 생성
    public ArticleRepositoryCustomImpl() {
        super(Article.class);
    }

    // hashtag 출력결과가 domain 모양이 아니고 # + 문자열
    // Querydsl이 자동 생성한 Qobject 사용 /src/main/generated
    @Override
    public List<String> findAllDistinctHashtags() {
        // QArticle 안에 article이 들어가 있어 꺼내옴
        QArticle article = QArticle.article;

        return from(article)
                .distinct() // select 시 # 추리기
                .select(article.hashtag) // hashtag 컬럼만 잡는다
                .where(article.hashtag.isNotNull())// 필요없는 정보 null을 제외
                .fetch();


    }
}
