package com.junesworld.projectboard.repository.querydsl;

import java.util.List;

public interface ArticleRepositoryCustom {
    // 입력 인자는 없고 해쉬태그만 추출
    List<String> findAllDistinctHashtags();
}
