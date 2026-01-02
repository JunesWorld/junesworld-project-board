package com.junesworld.projectboard.service;

import com.junesworld.projectboard.domain.Article;
import com.junesworld.projectboard.domain.UserAccount;
import com.junesworld.projectboard.domain.constant.SearchType;
import com.junesworld.projectboard.dto.ArticleDto;
import com.junesworld.projectboard.dto.ArticleWithCommentsDto;
import com.junesworld.projectboard.repository.ArticleRepository;
import com.junesworld.projectboard.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;

@Slf4j
@RequiredArgsConstructor // 필수 생성자 자동 생성 Annotation
@Transactional
@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserAccountRepository userAccountRepository;

    @Transactional(readOnly = true) // 수정 x, 단순한 검색
    // 검색 시 게시글 페이지를 반환 Page
    public Page<ArticleDto> searchArticles(SearchType searchType, String searchKeyword, Pageable pageable) {
        // searchKeyword 없을 때
        // 검색어 없이 게시글을 검색하면 게시글 페이지를 반환
        if (searchKeyword == null || searchKeyword.isBlank()) {
            return articleRepository.findAll(pageable).map(ArticleDto::from); // Article을 DTO로 만든다 from method 연결
        }

        return switch (searchType) {
            case TITLE -> articleRepository.findByTitleContaining(searchKeyword, pageable).map(ArticleDto::from);
            case CONTENT -> articleRepository.findByContentContaining(searchKeyword, pageable).map(ArticleDto::from);
            case ID -> articleRepository.findByUserAccount_UserIdContaining(searchKeyword, pageable).map(ArticleDto::from);
            case NICKNAME -> articleRepository.findByUserAccount_NicknameContaining(searchKeyword, pageable).map(ArticleDto::from);
            case HASHTAG -> articleRepository.findByHashtag("#" + searchKeyword, pageable).map(ArticleDto::from);
        };
    }

    // 단건 조회
    // DTO가 Article과 Comment 둘 다 가지고 있게 함, 댓글 리스트 포함
    @Transactional(readOnly = true)
    public ArticleWithCommentsDto getArticleWithComments(Long articleId) {

        return articleRepository.findById(articleId)
                .map(ArticleWithCommentsDto::from)
                .orElseThrow(() -> new EntityNotFoundException("게시글이 없습니다 - articleId: " + articleId));
    }

    @Transactional(readOnly = true)
    public ArticleDto getArticle(Long articleId) {
        return articleRepository.findById(articleId)
                .map(ArticleDto::from)
                .orElseThrow(() -> new EntityNotFoundException("게시글이 없습니다 - articleId: " + articleId));
    }

    // 게시글 정보를 입력하면, 게시글을 생성
    // void = return X
    // DTO 정보로 부터 Entity 하나 만들어서 save
    public void saveArticle(ArticleDto dto) {
        UserAccount userAccount = userAccountRepository.getReferenceById(dto.userAccountDto().userId());
        articleRepository.save(dto.toEntity(userAccount));


    }

    // 게시글의 수정정보를 입력하면 게시글을 수정한다
    public void updateArticle(Long articleId,  ArticleDto dto) {
        try {
            Article article = articleRepository.getReferenceById(articleId);
            UserAccount userAccount = userAccountRepository.getReferenceById(dto.userAccountDto().userId());

            // Article = UserAccount : User가 같은지 비교
            // 게시글 유저 = 인증된 사용자
            if (article.getUserAccount().equals(userAccount)) {
                if (dto.title() != null) {
                    article.setTitle(dto.title());
                }
                if (dto.content() != null) {
                    article.setContent(dto.content());
                }
                article.setHashtag(dto.hashtag());
            }
        } catch (EntityNotFoundException e) {
            log.warn("게시글 업데이트 실패. 게시글을 수정하는데 필요한 정보를 찾을 수 없습니다 - {}", e.getLocalizedMessage());
        }
    }

    public void deleteArticle(long articleId, String userId) {

        articleRepository.deleteByIdAndUserAccount_UserId(articleId, userId);
    }

    public long getArticleCount() {
        return articleRepository.count();
    }

    @Transactional(readOnly = true)
    public Page<ArticleDto> searchArticlesViaHashtag(String hashtag, Pageable pageable) {
        // hashtag 검색어가 없으면 빈페이지
        if (hashtag == null || hashtag.isBlank()){
            return Page.empty(pageable);
        }
        // 데이터가 있을때만 DTO로 바꿔서 준다
        return articleRepository.findByHashtag(hashtag, pageable).map(ArticleDto::from);

    }

    public List<String> getHashtags() {
        return articleRepository.findAllDistinctHashtags();
    }
}
